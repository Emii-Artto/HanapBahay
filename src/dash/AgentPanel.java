package dash;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.ArrayList;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

import hanapbahay.AppContext;
import model.Agent;
import model.Client;
import model.Property;
import model.User;
import model.Viewing;
import service.BaseService;
import service.ReportGenerator;

/**
 * The "Agent" section (first page after login): the agent's profile, the numbers for
 * their work, and their next viewings.
 */
public class AgentPanel extends JPanel implements DashboardSection {

	private static final long serialVersionUID = 1L;
	private Agent agent;
	private User user;
	private JLabel lblName;
	private JLabel lblRole;
	private JLabel lblUsername;
	private JLabel lblContact;
	private JLabel lblEmail;
	private StatCard cardListings;
	private StatCard cardClients;
	private StatCard cardViewings;
	private StatCard cardDeals;
	private AppTable tblViewings;
	private ReadOnlyTableModel viewingsModel;

	public AgentPanel() {
		setBackground(Theme.DARK);
		setBorder(new EmptyBorder(18, 24, 18, 24));
		setLayout(new BorderLayout(0, 14));

		JPanel pnlTop = new JPanel();
		pnlTop.setOpaque(false);
		add(pnlTop, BorderLayout.NORTH);
		pnlTop.setLayout(new BorderLayout(0, 14));

		// ---- profile card ----
		CardPanel pnlProfile = new CardPanel();
		pnlTop.add(pnlProfile, BorderLayout.NORTH);
		pnlProfile.setLayout(new BorderLayout(0, 0));

		JPanel pnlProfileText = new JPanel();
		pnlProfileText.setOpaque(false);
		pnlProfile.add(pnlProfileText, BorderLayout.CENTER);
		pnlProfileText.setLayout(new BorderLayout(0, 14));

		// name and role on top
		JPanel pnlNameRole = new JPanel();
		pnlNameRole.setOpaque(false);
		pnlProfileText.add(pnlNameRole, BorderLayout.NORTH);
		pnlNameRole.setLayout(new GridLayout(2, 1, 0, 2));

		lblName = new JLabel("Agent Name");
		lblName.setFont(Theme.TITLE);
		lblName.setForeground(Theme.WHITE);
		pnlNameRole.add(lblName);

		lblRole = new JLabel("Real Estate Agent");
		lblRole.setFont(Theme.BODY_BOLD);
		lblRole.setForeground(Theme.GOLD);
		pnlNameRole.add(lblRole);

		// the details below in three columns: a small caption above each value
		JPanel pnlDetails = new JPanel();
		pnlDetails.setOpaque(false);
		pnlProfileText.add(pnlDetails, BorderLayout.CENTER);
		pnlDetails.setLayout(new GridLayout(2, 3, 18, 4));

		pnlDetails.add(new CaptionLabel("Username"));
		pnlDetails.add(new CaptionLabel("Contact number"));
		pnlDetails.add(new CaptionLabel("Email"));

		lblUsername = new JLabel("-");
		lblUsername.setFont(Theme.BODY);
		lblUsername.setForeground(Theme.WHITE);
		pnlDetails.add(lblUsername);

		lblContact = new JLabel("-");
		lblContact.setFont(Theme.BODY);
		lblContact.setForeground(Theme.WHITE);
		pnlDetails.add(lblContact);

		lblEmail = new JLabel("-");
		lblEmail.setFont(Theme.BODY);
		lblEmail.setForeground(Theme.WHITE);
		pnlDetails.add(lblEmail);

		JPanel pnlProfileButtons = new JPanel();
		pnlProfileButtons.setOpaque(false);
		pnlProfile.add(pnlProfileButtons, BorderLayout.EAST);
		pnlProfileButtons.setLayout(new FlowLayout(FlowLayout.RIGHT, 0, 0));

		AppButton btnEditProfile = new AppButton("Edit profile", NavIcon.EDIT);
		btnEditProfile.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				editProfile();
			}
		});
		pnlProfileButtons.add(btnEditProfile);

		// ---- number cards ----
		JPanel pnlCards = new JPanel();
		pnlCards.setOpaque(false);
		pnlTop.add(pnlCards, BorderLayout.CENTER);
		pnlCards.setLayout(new GridLayout(1, 4, 14, 0));

		cardListings = new StatCard();
		cardListings.setIconType(NavIcon.PROPERTIES);
		cardListings.setTitle("My Listings");
		pnlCards.add(cardListings);

		cardClients = new StatCard();
		cardClients.setIconType(NavIcon.CLIENTS);
		cardClients.setTitle("My Clients");
		cardClients.setNote("registered buyers");
		pnlCards.add(cardClients);

		cardViewings = new StatCard();
		cardViewings.setIconType(NavIcon.VIEWING);
		cardViewings.setTitle("Upcoming Viewings");
		cardViewings.setNote("scheduled from today");
		pnlCards.add(cardViewings);

		cardDeals = new StatCard();
		cardDeals.setIconType(NavIcon.DEALS);
		cardDeals.setTitle("Completed Deals");
		pnlCards.add(cardDeals);

		// ---- next viewings ----
		JPanel pnlViewings = new JPanel();
		pnlViewings.setOpaque(false);
		add(pnlViewings, BorderLayout.CENTER);
		pnlViewings.setLayout(new BorderLayout(0, 8));

		JLabel lblNextViewings = new JLabel("Next Viewings");
		lblNextViewings.setFont(Theme.HEADING);
		lblNextViewings.setForeground(Theme.GOLD);
		pnlViewings.add(lblNextViewings, BorderLayout.NORTH);

		AppScrollPane scrollViewings = new AppScrollPane();
		pnlViewings.add(scrollViewings, BorderLayout.CENTER);

		tblViewings = new AppTable();
		viewingsModel = new ReadOnlyTableModel(new String[] { "Date", "Time", "Client", "Property" });
		tblViewings.setModel(viewingsModel);
		tblViewings.setEmptyMessage(NavIcon.VIEWING, "No upcoming viewings",
				"Scheduled visits from today on show here.");
		scrollViewings.setViewportView(tblViewings);
	}

	@Override
	public String getPageSubtitle() {
		return "Your profile, your numbers and your next viewings";
	}

	public void setUser(User user) {
		this.user = user;
	}

	@Override
	public void setAgent(Agent agent) {
		this.agent = agent;
	}

	@Override
	public String getPageTitle() {
		return "Agent";
	}

	@Override
	public void refresh() {
		lblName.setText(agent.getFullName());
		lblRole.setText(agent.getRoleLabel()); // Person's abstract method, Agent's version
		lblUsername.setText(user == null ? "-" : user.getUsername());
		lblContact.setText(agent.getContactNumber());
		lblEmail.setText(agent.getEmail() == null || agent.getEmail().isEmpty() ? "-" : agent.getEmail());

		ReportGenerator reports = AppContext.reportGenerator();
		int id = agent.getAgentId();
		ArrayList<Property> properties = reports.getProperties(id);
		cardListings.setValue(String.valueOf(properties.size()));
		cardListings.setNote(reports.countStatus(properties, Property.AVAILABLE) + " available, "
				+ reports.countStatus(properties, Property.RESERVED) + " reserved, "
				+ reports.countStatus(properties, Property.SOLD) + " sold");
		ArrayList<Client> clients = reports.getClients(id);
		cardClients.setValue(String.valueOf(clients.size()));
		cardViewings.setValue(String.valueOf(reports.countUpcomingViewings(id)));
		cardDeals.setValue(String.valueOf(reports.countCompletedDeals(id)));
		cardDeals.setNote("worth " + BaseService.peso(reports.getTotalSales(id)));

		// scheduled viewings from today on, earliest first (the list comes newest first)
		viewingsModel.setRowCount(0);
		ArrayList<Viewing> viewings = AppContext.viewingService().getViewings(id);
		String today = LocalDate.now().toString();
		for (int i = viewings.size() - 1; i >= 0; i--) {
			Viewing v = viewings.get(i);
			if (Viewing.SCHEDULED.equals(v.getStatus()) && v.getViewingDate().compareTo(today) >= 0) {
				viewingsModel.addRow(new Object[] { v.getViewingDate(), v.getViewingTime(),
						ReportGenerator.clientName(clients, v.getClientId()),
						ReportGenerator.propertyTitle(properties, v.getPropertyId()) });
			}
		}
	}

	private void editProfile() {
		ProfileDialog dialog = new ProfileDialog();
		dialog.setAgent(agent);
		dialog.setLocationRelativeTo(SwingUtilities.getWindowAncestor(this));
		dialog.setVisible(true);
		if (dialog.wasSaved()) {
			refresh();
		}
	}
}
