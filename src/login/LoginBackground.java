package login;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.JPanel;

import dash.Theme;

/**
 * The background behind the login card: a dark gradient with a warm gold glow in the
 * top-left corner. It only paints; the card is added on top of it in LoginFrame.
 */
public class LoginBackground extends JPanel {

	private static final long serialVersionUID = 1L;

	@Override
	protected void paintComponent(Graphics g) {
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setPaint(new GradientPaint(0, 0, new Color(58, 48, 34), getWidth(), getHeight(), Theme.PANEL));
		g2.fillRect(0, 0, getWidth(), getHeight());
		g2.dispose();
	}
}
