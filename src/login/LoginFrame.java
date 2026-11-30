package login;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

import hanapbahay.AppContext;
import model.Agent;
import model.User;
import service.UserService;

import dash.AdminDashboard;
import dash.AppButton;
import dash.AppComboBox;
import dash.AppPasswordField;
import dash.AppTextField;
import dash.CaptionLabel;
import dash.CardPanel;
import dash.ChangePasswordDialog;
import dash.MainDashboard;
import dash.NavIcon;
import dash.Theme;

/**
 * 3.2.1 Authentication: the login screen (UI member's design, made in WindowBuilder style).
 * A rounded card with the login form on the left and the house photo (BrandPanel) on the right.
 * UserService checks the username and password against MySQL. Invalid input shows an error
 * message and the user stays on this screen (5.3.3).
 */
public class LoginFrame extends JFrame {

	private static final long serialVersionUID = 1L;
	private static final String AGENT = "Agent";
	private static final String ADMIN = "Admin";
	private static final String OWNER = "Owner";

	private JPanel contentPane;
	private AppComboBox<String> cboAccountType;
	private AppTextField txtUsername;
	private AppPasswordField txtPassword;
	private JButton btnShowPassword;

	/** Runs the login screen alone (for testing the design). The app normally starts from Main. */
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				new LoginFrame().setVisible(true);
			}
		});
	}

	public LoginFrame() {
		setTitle("HanapBahay - Login");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 1100, 700);
		setMinimumSize(new Dimension(900, 620));
		setLocationRelativeTo(null);
		contentPane = new LoginBackground();
		contentPane.setBorder(new EmptyBorder(26, 26, 26, 26));
		setContentPane(contentPane);
		contentPane.setLayout(new BorderLayout(0, 0));

		// the rounded card: form on the left, photo on the right
		CardPanel pnlCard = new CardPanel();
		pnlCard.setBackground(Theme.DARK);
		pnlCard.setBorder(new EmptyBorder(14, 14, 14, 14));
		contentPane.add(pnlCard, BorderLayout.CENTER);
		pnlCard.setLayout(new GridLayout(1, 2, 14, 0));

		// ================= LEFT: the login form (centered) =================
		JPanel pnlLeft = new JPanel();
		pnlLeft.setOpaque(false);
		pnlCard.add(pnlLeft);
		pnlLeft.setLayout(new GridBagLayout());

		JPanel pnlForm = new JPanel();
		pnlForm.setOpaque(false);
		pnlForm.setPreferredSize(new Dimension(340, 480));
		pnlLeft.add(pnlForm);
		pnlForm.setLayout(null);

		JLabel lblWelcome = new JLabel("<html><div style='text-align:center'>Your dream home is just<br>"
				+ "<font color='#D6AD62'>one decision away.</font></div></html>");
		lblWelcome.setHorizontalAlignment(SwingConstants.CENTER);
		lblWelcome.setFont(new Font("Georgia", Font.BOLD, 26));
		lblWelcome.setForeground(Theme.WHITE);
		lblWelcome.setBounds(0, 0, 340, 80);
		pnlForm.add(lblWelcome);

		JLabel lblSubtitle = new JLabel("Log in to access your account.");
		lblSubtitle.setHorizontalAlignment(SwingConstants.CENTER);
		lblSubtitle.setFont(Theme.BODY);
		lblSubtitle.setForeground(Theme.MUTED);
		lblSubtitle.setBounds(0, 84, 340, 20);
		pnlForm.add(lblSubtitle);

		CaptionLabel lblAccountType = new CaptionLabel("Account type");
		lblAccountType.setBounds(0, 122, 340, 16);
		pnlForm.add(lblAccountType);

		cboAccountType = new AppComboBox<String>();
		cboAccountType.addItem(AGENT);
		cboAccountType.addItem(ADMIN);
		cboAccountType.addItem(OWNER);
		cboAccountType.setBounds(0, 140, 340, 40);
		pnlForm.add(cboAccountType);

		CaptionLabel lblUsername = new CaptionLabel("Username");
		lblUsername.setBounds(0, 194, 340, 16);
		pnlForm.add(lblUsername);

		txtUsername = new AppTextField();
		txtUsername.setPlaceholder("Enter your username");
		txtUsername.setBounds(0, 212, 340, 40);
		pnlForm.add(txtUsername);

		CaptionLabel lblPassword = new CaptionLabel("Password");
		lblPassword.setBounds(0, 266, 340, 16);
		pnlForm.add(lblPassword);

		// the eye inside the password field shows or hides the password
		// (added before the field so it is drawn on top of it)
		btnShowPassword = new JButton(new NavIcon(NavIcon.EYE_OFF, 18, Theme.MUTED));
		btnShowPassword.setToolTipText("Show password");
		btnShowPassword.setContentAreaFilled(false);
		btnShowPassword.setBorderPainted(false);
		btnShowPassword.setFocusable(false);
		btnShowPassword.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btnShowPassword.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				toggleShowPassword();
			}
		});
		btnShowPassword.setBounds(302, 286, 34, 36);
		pnlForm.add(btnShowPassword);

		txtPassword = new AppPasswordField();
		txtPassword.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.CARD_BORDER),
				new EmptyBorder(6, 10, 6, 40)));
		txtPassword.setBounds(0, 284, 340, 40);
		pnlForm.add(txtPassword);

		JLabel lblForgot = new JLabel("Forgot password?");
		lblForgot.setHorizontalAlignment(SwingConstants.RIGHT);
		lblForgot.setFont(Theme.SMALL_BOLD);
		lblForgot.setForeground(Theme.GOLD);
		lblForgot.setCursor(new Cursor(Cursor.HAND_CURSOR));
		lblForgot.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				showForgotPassword();
			}
		});
		lblForgot.setBounds(190, 330, 150, 20);
		pnlForm.add(lblForgot);

		AppButton btnSignIn = new AppButton("Sign In");
		btnSignIn.setFont(new Font("Segoe UI", Font.BOLD, 15));
		btnSignIn.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				doLogin();
			}
		});
		btnSignIn.setBounds(0, 362, 340, 46);
		pnlForm.add(btnSignIn);
		getRootPane().setDefaultButton(btnSignIn); // pressing Enter clicks Sign In

		// a line with "AUTHORIZED USERS ONLY" in the middle
		JSeparator sepLeft = new JSeparator();
		sepLeft.setForeground(Theme.LINE);
		sepLeft.setBackground(Theme.DARK);
		sepLeft.setBounds(0, 437, 85, 2);
		pnlForm.add(sepLeft);

		JLabel lblAuthorized = new JLabel("AUTHORIZED USERS ONLY");
		lblAuthorized.setHorizontalAlignment(SwingConstants.CENTER);
		lblAuthorized.setFont(new Font("Segoe UI", Font.BOLD, 10));
		lblAuthorized.setForeground(Theme.MUTED);
		lblAuthorized.setBounds(85, 428, 170, 18);
		pnlForm.add(lblAuthorized);

		JSeparator sepRight = new JSeparator();
		sepRight.setForeground(Theme.LINE);
		sepRight.setBackground(Theme.DARK);
		sepRight.setBounds(255, 437, 85, 2);
		pnlForm.add(sepRight);

		// No sign-up here: accounts are given by the Owner or an Admin (3.1.9)
		JLabel lblNoAccount = new JLabel("No account? Ask your administrator for one.");
		lblNoAccount.setHorizontalAlignment(SwingConstants.CENTER);
		lblNoAccount.setFont(Theme.BODY);
		lblNoAccount.setForeground(Theme.MUTED);
		lblNoAccount.setBounds(0, 458, 340, 20);
		pnlForm.add(lblNoAccount);

		// ================= RIGHT: the house photo with the brand and slogan =================
		BrandPanel pnlBrand = new BrandPanel();
		pnlBrand.setBorder(new EmptyBorder(24, 28, 30, 28));
		pnlCard.add(pnlBrand);
		pnlBrand.setLayout(new BorderLayout(0, 0));

		JLabel lblBrand = new JLabel("HANAPBAHAY");
		lblBrand.setIcon(new NavIcon(NavIcon.PROPERTIES, 22, Theme.GOLD));
		lblBrand.setIconTextGap(10);
		lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 18));
		lblBrand.setForeground(Theme.GOLD);
		pnlBrand.add(lblBrand, BorderLayout.NORTH);

		JPanel pnlCaption = new JPanel();
		pnlCaption.setOpaque(false);
		pnlBrand.add(pnlCaption, BorderLayout.SOUTH);
		pnlCaption.setLayout(new BorderLayout(0, 8));

		JLabel lblPerfect = new JLabel("<html>Find your<br>perfect property.</html>");
		lblPerfect.setFont(new Font("Georgia", Font.BOLD, 26));
		lblPerfect.setForeground(Theme.WHITE);
		pnlCaption.add(lblPerfect, BorderLayout.NORTH);

		JLabel lblDescription = new JLabel(
				"<html>Manage property listings, buyers, viewings and deals in one convenient platform.</html>");
		lblDescription.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		lblDescription.setForeground(new Color(220, 222, 228));
		pnlCaption.add(lblDescription, BorderLayout.CENTER);
	}

	/** Shows or hides the password, and switches the eye icon. */
	private void toggleShowPassword() {
		boolean hidden = txtPassword.getEchoChar() != 0;
		txtPassword.setEchoChar(hidden ? (char) 0 : '•');
		btnShowPassword.setIcon(new NavIcon(hidden ? NavIcon.EYE : NavIcon.EYE_OFF, 18, Theme.MUTED));
		btnShowPassword.setToolTipText(hidden ? "Hide password" : "Show password");
	}

	/** There is no self-service reset: an Admin or the Owner gives a temporary password (3.1.9). */
	private void showForgotPassword() {
		JOptionPane.showMessageDialog(this,
				"Please ask your administrator to reset your password in Manage Users.\n"
						+ "You will get a temporary password, and you will choose a new one when you log in.",
				"Forgot password", JOptionPane.INFORMATION_MESSAGE);
	}

	/** Checks the login with the backend and opens the right window. */
	private void doLogin() {
		UserService service = AppContext.userService();
		User user = service.login(txtUsername.getText(), new String(txtPassword.getPassword()));
		if (user == null) {
			JOptionPane.showMessageDialog(this, service.getMessage(), "Cannot log in", JOptionPane.WARNING_MESSAGE);
			return;
		}
		// the chosen account type must match the account's role ("Agent", "Admin" or "Owner")
		if (!user.getRoleLabel().equals(cboAccountType.getSelectedItem())) {
			JOptionPane.showMessageDialog(this,
					"This is " + (user.isAgent() ? "an " : "the ") + user.getRoleLabel() + " account.\nPlease choose \""
							+ user.getRoleLabel() + "\" as the account type.",
					"Wrong account type", JOptionPane.WARNING_MESSAGE);
			return;
		}

		// a temporary password (the Owner's starting password, or one made or reset in Manage Users)
		// must be replaced before the user can continue
		if (user.mustChangePassword()) {
			ChangePasswordDialog dialog = new ChangePasswordDialog();
			dialog.setUser(user, true);
			dialog.setLocationRelativeTo(this);
			dialog.setVisible(true);
			if (!dialog.wasChanged()) {
				JOptionPane.showMessageDialog(this, "You must choose a new password before you can continue.",
						"Temporary password", JOptionPane.WARNING_MESSAGE);
				txtPassword.setText("");
				return;
			}
		}

		if (user.canManageAgents()) { // Owner and Admins
			AdminDashboard admin = new AdminDashboard();
			admin.startSession(user);
			admin.setVisible(true);
		} else {
			Agent agent = service.getAgentProfile(user);
			if (agent == null) {
				JOptionPane.showMessageDialog(this, service.getMessage(), "Cannot log in",
						JOptionPane.WARNING_MESSAGE);
				return;
			}
			MainDashboard main = new MainDashboard();
			main.startSession(user, agent);
			main.setVisible(true);
		}
		dispose(); // close the login window
	}
}
