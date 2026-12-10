// Touch scrolling for the UYAP editor on a phone.
//
// Under Xwayland a finger arrives in Java as a mouse: a drag selects text instead of scrolling, and Swing
// knows no swipe. This starts the editor with an event queue in front that turns a finger drag over any
// scrollable area (the page, lists, dialogs) into scrolling, with a little momentum after a flick:
//   tap               passes through as a click (double taps too)
//   drag              scrolls what's under the finger
//   hold still ½ s    then drag: the old mouse behavior, selecting text
// Scrollbars, the ribbon and anything not inside a scroll pane get the mouse events unchanged.
//
// With no window manager there's no title bar either, so the window's title (the editor's version and
// the open file) is shown at the right end of the menu bar instead.
//
//   java -cp '<editor jars>:<this dir>' UyapTouch <editor main class> <its arguments>
import java.awt.*;
import java.awt.event.*;
import java.util.regex.*;
import javax.swing.*;

public class UyapTouch extends EventQueue {
  static final int SLOP = 12;          // px a finger may wander and still be a tap
  static final int HOLD_MS = 500;      // hold this long without moving to select instead of scroll

  enum Mode { IDLE, WAIT, SCROLL, PASS }
  Mode mode = Mode.IDLE;
  MouseEvent press;                    // the press held back until we know what the finger does
  JViewport port;
  Point start, startView;
  javax.swing.Timer hold, fling;
  long lastT; double lastY, lastX, vy, vx;

  public static void main(String[] args) throws Exception {
    Toolkit.getDefaultToolkit().getSystemEventQueue().push(new UyapTouch());
    SwingUtilities.invokeLater(() -> new javax.swing.Timer(1000, a -> showTitles()).start());
    String[] rest = new String[args.length - 1];
    System.arraycopy(args, 1, rest, 0, rest.length);
    Class.forName(args[0]).getMethod("main", String[].class).invoke(null, (Object) rest);
  }

  // "Doküman Editörü v5.4.20 - isimsiz.UDF (/root/.uki/isimsiz.UDF)" → "isimsiz.UDF · v5.4.20"
  static final Pattern TITLE = Pattern.compile("(v\\d+(?:\\.\\d+)+)\\s*(?:-\\s*([^(]*?))?\\s*(?:\\(.*)?$");

  static void showTitles() {
    for (Frame f : Frame.getFrames()) {
      if (!(f instanceof JFrame) || !f.isShowing()) continue;
      JMenuBar bar = ((JFrame) f).getJMenuBar();
      String title = f.getTitle();
      if (bar == null || title == null) continue;
      JLabel label = (JLabel) bar.getClientProperty("uyapTitle");
      if (label == null) {
        label = new JLabel();
        label.setFont(label.getFont().deriveFont(Font.PLAIN, label.getFont().getSize2D() * 0.85f));
        label.setForeground(new Color(0x55, 0x55, 0x55));
        label.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 6));
        label.setMinimumSize(new Dimension(0, 0));
        bar.add(Box.createHorizontalGlue());
        bar.add(label);
        bar.putClientProperty("uyapTitle", label);
      }
      Matcher m = TITLE.matcher(title);
      String version = "", file = title;
      if (m.find()) {
        version = m.group(1);
        file = m.group(2) == null ? "" : m.group(2).trim();
      }
      // a signed document's title ends in "(İmzalı doküman)": a check mark before its name says so
      if (title.contains("(İmzalı")) file = "✓ " + file;
      String text = fit(label, bar, file, version);
      if (!text.equals(label.getText())) {
        label.setText(text);
        label.setToolTipText(title);
        bar.revalidate();
        bar.repaint();
      }
    }
  }

  // the room the menus leave in the bar; a long file name is shortened in the middle (its start and its
  // extension stay) so the version always shows, and on a very narrow bar only the version does
  static String fit(JLabel label, JMenuBar bar, String file, String version) {
    int used = 0;
    for (Component c : bar.getComponents()) {
      if (c != label && c.isVisible()) used += c.getPreferredSize().width;
    }
    Insets bi = bar.getInsets(), li = label.getInsets();
    int room = bar.getWidth() - used - bi.left - bi.right - li.left - li.right - 2;
    FontMetrics fm = label.getFontMetrics(label.getFont());
    String sep = " · ";
    if (file.isEmpty()) return fm.stringWidth(version) <= room ? version : "";
    if (version.isEmpty()) return elide(fm, file, room);
    if (fm.stringWidth(file + sep + version) <= room) return file + sep + version;
    int left = room - fm.stringWidth(sep + version);
    if (left < fm.stringWidth("a…a")) return fm.stringWidth(version) <= room ? version : "";
    return elide(fm, file, left) + sep + version;
  }

  static String elide(FontMetrics fm, String s, int room) {
    if (fm.stringWidth(s) <= room) return s;
    int dot = s.lastIndexOf('.');
    String tail = dot > 0 && s.length() - dot <= 6 ? s.substring(dot) : "";
    String head = s.substring(0, s.length() - tail.length());
    // keep the end of the name a little too, as files often differ there ("…-2.UDF")
    for (int n = head.length() - 1; n > 0; n--) {
      int back = Math.min(3, n / 3);
      String t = head.substring(0, n - back) + "…" + head.substring(head.length() - back) + tail;
      if (fm.stringWidth(t) <= room) return t;
    }
    return fm.stringWidth("…" + tail) <= room ? "…" + tail : "";
  }

  @Override protected void dispatchEvent(AWTEvent e) {
    if (!(e instanceof MouseEvent) || e instanceof MouseWheelEvent) { super.dispatchEvent(e); return; }
    MouseEvent m = (MouseEvent) e;
    try {
      switch (m.getID()) {
        case MouseEvent.MOUSE_PRESSED: if (onPress(m)) return; break;
        case MouseEvent.MOUSE_DRAGGED: if (onDrag(m)) return; break;
        case MouseEvent.MOUSE_RELEASED: if (onRelease(m)) return; break;
      }
    } catch (RuntimeException ex) {
      mode = Mode.IDLE;
    }
    super.dispatchEvent(e);
  }

  boolean onPress(MouseEvent m) {
    stopFling();
    if (m.getButton() != MouseEvent.BUTTON1) { mode = Mode.IDLE; return false; }
    Component c = SwingUtilities.getDeepestComponentAt((Component) m.getSource(), m.getX(), m.getY());
    if (c == null) c = (Component) m.getSource();
    if (c instanceof JScrollBar || SwingUtilities.getAncestorOfClass(JScrollBar.class, c) != null) { mode = Mode.IDLE; return false; }
    JViewport v = (JViewport) SwingUtilities.getAncestorOfClass(JViewport.class, c);
    if (c instanceof JViewport) v = (JViewport) c;
    if (v == null || v.getView() == null || !scrollable(v)) { mode = Mode.IDLE; return false; }
    port = v;
    press = m;
    start = m.getLocationOnScreen();
    startView = v.getViewPosition();
    lastT = m.getWhen(); lastY = start.y; lastX = start.x; vy = vx = 0;
    mode = Mode.WAIT;
    hold = new javax.swing.Timer(HOLD_MS, a -> {
      if (mode == Mode.WAIT) { mode = Mode.PASS; super.dispatchEvent(press); }
    });
    hold.setRepeats(false);
    hold.start();
    return true;
  }

  static boolean scrollable(JViewport v) {
    Dimension view = v.getViewSize(), ext = v.getExtentSize();
    return view.height > ext.height || view.width > ext.width;
  }

  boolean onDrag(MouseEvent m) {
    if (mode == Mode.PASS || mode == Mode.IDLE) return false;
    Point p = m.getLocationOnScreen();
    int dx = p.x - start.x, dy = p.y - start.y;
    if (mode == Mode.WAIT) {
      if (Math.abs(dx) < SLOP && Math.abs(dy) < SLOP) return true;
      hold.stop();
      mode = Mode.SCROLL;
    }
    scrollTo(startView.x - dx, startView.y - dy);
    long dt = Math.max(1, m.getWhen() - lastT);
    vy = 0.6 * vy + 0.4 * (p.y - lastY) / dt;
    vx = 0.6 * vx + 0.4 * (p.x - lastX) / dt;
    lastT = m.getWhen(); lastY = p.y; lastX = p.x;
    return true;
  }

  boolean onRelease(MouseEvent m) {
    if (mode == Mode.WAIT) {           // a tap: send the press we held back, then this release
      hold.stop();
      mode = Mode.IDLE;
      super.dispatchEvent(press);
      return false;
    }
    if (mode == Mode.SCROLL) {
      if (m.getWhen() - lastT < 80) startFling(vx, vy);
      mode = Mode.IDLE;
      return true;
    }
    if (mode == Mode.PASS) mode = Mode.IDLE;
    return false;
  }

  void scrollTo(int x, int y) {
    Dimension view = port.getViewSize(), ext = port.getExtentSize();
    x = Math.max(0, Math.min(x, view.width - ext.width));
    y = Math.max(0, Math.min(y, view.height - ext.height));
    port.setViewPosition(new Point(x, y));
  }

  void startFling(double vx0, double vy0) {
    final double[] v = { vx0 * 16, vy0 * 16 };   // px per 16 ms frame
    final JViewport p = port;
    fling = new javax.swing.Timer(16, a -> {
      v[0] *= 0.94; v[1] *= 0.94;
      if (Math.abs(v[0]) < 0.5 && Math.abs(v[1]) < 0.5) { stopFling(); return; }
      port = p;
      Point at = p.getViewPosition();
      scrollTo(at.x - (int) Math.round(v[0]), at.y - (int) Math.round(v[1]));
    });
    fling.start();
  }

  void stopFling() {
    if (fling != null) { fling.stop(); fling = null; }
  }
}
