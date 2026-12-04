package dash;

import java.awt.Container;
import java.awt.Cursor;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPasswordField;
import javax.swing.border.EmptyBorder;

/** A password field in the dark style, with an optional eye button to show the password. */
public class AppPasswordField extends JPasswordField {

	private static final long serialVersionUID = 1L;

	public AppPasswordField() {
		setFont(Theme.BODY);
		setBackground(Theme.FIELD);
		setForeground(Theme.WHITE);
		setCaretColor(Theme.GOLD);
		setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.CARD_BORDER),
				new EmptyBorder(6, 10, 6, 10)));
	}

	/**
	 * Puts an eye button inside the right side of this field, like on the login screen.
	 * Clicking it shows the password; clicking again hides it.
	 * Call it after setBounds() and after the field was added to the panel.
	 */
	public void addEyeButton(Container panel) {
		final AppPasswordField field = this;
		final JButton btnEye = new JButton(new NavIcon(NavIcon.EYE_OFF, 18, Theme.MUTED));
		btnEye.setToolTipText("Show password");
		btnEye.setContentAreaFilled(false);
		btnEye.setBorderPainted(false);
		btnEye.setFocusable(false);
		btnEye.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btnEye.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				boolean hidden = field.getEchoChar() != 0;
				field.setEchoChar(hidden ? (char) 0 : '•');
				btnEye.setIcon(new NavIcon(hidden ? NavIcon.EYE : NavIcon.EYE_OFF, 18, Theme.MUTED));
				btnEye.setToolTipText(hidden ? "Hide password" : "Show password");
			}
		});
		// room on the right of the field so the text does not run under the eye
		setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.CARD_BORDER),
				new EmptyBorder(6, 10, 6, 40)));
		btnEye.setBounds(getX() + getWidth() - 38, getY(), 34, getHeight());
		panel.add(btnEye, 0); // index 0 = drawn on top of the field
	}
}
