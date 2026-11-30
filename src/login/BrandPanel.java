package login;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;

import javax.imageio.ImageIO;
import javax.swing.JPanel;

import dash.Theme;

/**
 * The right side of the login screen: the house photo with rounded corners (UI member's design).
 * The photo fills the panel without stretching (extra parts are cut off), and the top and bottom
 * are darkened so the white text on it is easy to read. The text itself is added in LoginFrame.
 * The photo is the file images/login-house.jpg next to this class.
 */
public class BrandPanel extends JPanel {

	private static final long serialVersionUID = 1L;
	private static final int CORNER = 24;

	private BufferedImage photo; // the original photo (null if the file is missing)
	private BufferedImage ready; // the photo already sized, rounded and darkened for the current size

	public BrandPanel() {
		setOpaque(false); // paintComponent draws the rounded photo
		URL file = BrandPanel.class.getResource("images/login-house.jpg");
		try {
			if (file != null) {
				photo = ImageIO.read(file);
			}
		} catch (IOException e) {
			System.out.println("Cannot load the login photo: " + e.getMessage());
		}
	}

	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);
		int w = getWidth();
		int h = getHeight();
		if (w <= 0 || h <= 0) {
			return;
		}
		// the picture is made again only when the panel changes size
		if (ready == null || ready.getWidth() != w || ready.getHeight() != h) {
			ready = makePicture(w, h);
		}
		g.drawImage(ready, 0, 0, null);
	}

	/** Makes the rounded, darkened photo in the size of the panel. */
	private BufferedImage makePicture(int w, int h) {
		BufferedImage picture = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g2 = picture.createGraphics();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

		// 1. the rounded shape
		g2.setColor(Color.WHITE);
		g2.fillRoundRect(0, 0, w, h, CORNER, CORNER);

		// 2. the photo (or a dark gradient if it is missing), only inside the rounded shape
		g2.setComposite(AlphaComposite.SrcIn);
		if (photo != null) {
			double scale = Math.max((double) w / photo.getWidth(), (double) h / photo.getHeight());
			int photoW = (int) Math.ceil(photo.getWidth() * scale);
			int photoH = (int) Math.ceil(photo.getHeight() * scale);
			Image sized = photo.getScaledInstance(photoW, photoH, Image.SCALE_SMOOTH);
			g2.drawImage(sized, (w - photoW) / 2, (h - photoH) / 2, null);
		} else {
			g2.setPaint(new GradientPaint(0, 0, new Color(60, 52, 40), w, h, Theme.PANEL));
			g2.fillRect(0, 0, w, h);
		}

		// 3. darker top and bottom so the text on the photo can be read
		g2.setComposite(AlphaComposite.SrcAtop);
		int top = h / 4;
		g2.setPaint(new GradientPaint(0, 0, new Color(15, 17, 22, 170), 0, top, new Color(15, 17, 22, 0)));
		g2.fillRect(0, 0, w, top);
		int bottom = h * 45 / 100;
		g2.setPaint(new GradientPaint(0, h - bottom, new Color(15, 17, 22, 0), 0, h, new Color(15, 17, 22, 235)));
		g2.fillRect(0, h - bottom, w, bottom);
		g2.dispose();
		return picture;
	}
}
