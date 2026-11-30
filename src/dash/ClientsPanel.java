package dash;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import hanapbahay.AppContext;
import model.Agent;
import model.Client;
import service.BaseService;
import service.ClientService;

/**
 * 3.1.3 Client Management: register and manage buyers, search by name or contact
 * number (5.4.5), and Find Matches (5.4.6).
 */
public class ClientsPanel extends JPanel implements DashboardSection {

	private static final long serialVersionUID = 1L;
	private Agent agent;
	private ArrayList<Client> shown = new ArrayList<Client>();
	private AppTextField txtSearch;
	private Timer searchTimer; // waits until the user stops typing, then searches
	private JLabel lblResult;
	private AppTable table;
	private ReadOnlyTableModel tableModel;

	public ClientsPanel() {
		setBackground(Theme.DARK);
		setBorder(new EmptyBorder(18, 24, 18, 24));
		setLayout(new BorderLayout(0, 14));

		JPanel pnlTop = new JPanel();
		pnlTop.setOpaque(false);
		add(pnlTop, BorderLayout.NORTH);
		pnlTop.setLayout(new BorderLayout(0, 14));

		// ---- search (filters while typing, like the Properties page) ----
		CardPanel pnlSearch = new CardPanel();
		pnlTop.add(pnlSearch, BorderLayout.NORTH);
		pnlSearch.setLayout(new BorderLayout(10, 6));

		CaptionLabel lblSearch = new CaptionLabel("Search by name or contact number");
		pnlSearch.add(lblSearch, BorderLayout.NORTH);

		txtSearch = new AppTextField();
		txtSearch.setPlaceholder("Type a name or contact number");
		txtSearch.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				refresh(); // pressing Enter searches right away
			}
		});
		pnlSearch.add(txtSearch, BorderLayout.CENTER);

		// when the user stops typing for 0.3 seconds, the list is searched again
		searchTimer = new Timer(300, new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				refresh();
			}
		});
		searchTimer.setRepeats(false);
		txtSearch.getDocument().addDocumentListener(new DocumentListener() {
			public void insertUpdate(DocumentEvent e) {
				searchTimer.restart();
			}

			public void removeUpdate(DocumentEvent e) {
				searchTimer.restart();
			}

			public void changedUpdate(DocumentEvent e) {
				searchTimer.restart();
			}
		});

		// ---- toolbar: how many clients on the left, the actions on the right ----
		JPanel pnlToolbar = new JPanel();
		pnlToolbar.setOpaque(false);
		pnlTop.add(pnlToolbar, BorderLayout.SOUTH);
		pnlToolbar.setLayout(new BorderLayout(12, 0));

		lblResult = new JLabel(" ");
		lblResult.setFont(Theme.BODY);
		lblResult.setForeground(Theme.MUTED);
		pnlToolbar.add(lblResult, BorderLayout.CENTER);

		JPanel pnlButtons = new JPanel();
		pnlButtons.setOpaque(false);
		pnlToolbar.add(pnlButtons, BorderLayout.EAST);
		pnlButtons.setLayout(new FlowLayout(FlowLayout.RIGHT, 8, 0));

		AppButton btnMatches = new AppButton("Find matches", NavIcon.SEARCH);
		btnMatches.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				findMatches();
			}
		});
		pnlButtons.add(btnMatches);

		AppButton btnEdit = new AppButton("Edit", NavIcon.EDIT);
		btnEdit.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				Client selected = getSelected();
				if (selected != null) {
					openForm(selected);
				}
			}
		});
		pnlButtons.add(btnEdit);

		AppButton btnDelete = new AppButton("Delete", NavIcon.DELETE);
		btnDelete.setForeground(Theme.RED);
		btnDelete.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				deleteSelected();
			}
		});
		pnlButtons.add(btnDelete);

		AppButton btnAdd = new AppButton("Add client");
		btnAdd.setIcon(new NavIcon(NavIcon.PLUS));
		btnAdd.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				openForm(null);
			}
		});
		pnlButtons.add(btnAdd);

		// ---- table ----
		AppScrollPane scrollTable = new AppScrollPane();
		add(scrollTable, BorderLayout.CENTER);

		table = new AppTable();
		tableModel = new ReadOnlyTableModel(
				new String[] { "Name", "Contact Number", "Email", "Budget", "Preferred Location", "Preferred Type",
						"Payment Plan" });
		table.setModel(tableModel);
		table.dimUntilSelected(new AppButton[] { btnMatches, btnEdit, btnDelete });
		scrollTable.setViewportView(table);
	}

	@Override
	public String getPageSubtitle() {
		return "Your buyers and what they're looking for";
	}

	@Override
	public void setAgent(Agent agent) {
		this.agent = agent;
	}

	@Override
	public String getPageTitle() {
		return "Clients";
	}

	private int agentId() {
		return agent == null ? 0 : agent.getAgentId();
	}

	@Override
	public void refresh() {
		shown = AppContext.clientService().search(agentId(), txtSearch.getText());
		tableModel.setRowCount(0);
		for (Client c : shown) {
			tableModel.addRow(new Object[] { c.getFullName(), c.getContactNumber(), c.getEmail(),
					BaseService.peso(c.getBudget()), c.getPreferredLocation(), c.getPreferredType(),
					c.getPreferredPaymentName() });
		}
		lblResult.setText(shown.size() + (shown.size() == 1 ? " client" : " clients")
				+ ". Select one, then Find matches to see properties that fit.");
		if (txtSearch.getText().trim().isEmpty()) {
			table.setEmptyMessage(NavIcon.CLIENTS, "No clients yet", "Click Add client to register a buyer.");
		} else {
			table.setEmptyMessage(NavIcon.SEARCH, "No clients match your search", "Check the spelling, or clear the search box.");
		}
	}

	private Client getSelected() {
		int row = table.getSelectedRow();
		if (row < 0) {
			JOptionPane.showMessageDialog(this, "Please select a client in the table first.", "Clients",
					JOptionPane.WARNING_MESSAGE);
			return null;
		}
		return shown.get(row);
	}

	private void openForm(Client client) {
		ClientFormDialog form = new ClientFormDialog();
		form.setAgentId(agentId());
		if (client != null) {
			form.setClient(client);
		}
		form.setLocationRelativeTo(SwingUtilities.getWindowAncestor(this));
		form.setVisible(true);
		if (form.wasSaved()) {
			refresh();
		}
	}

	private void deleteSelected() {
		Client selected = getSelected();
		if (selected == null) {
			return;
		}
		int answer = JOptionPane.showConfirmDialog(this, "Delete the client " + selected.getFullName() + "?",
				"Delete Client", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
		if (answer != JOptionPane.YES_OPTION) {
			return;
		}
		ClientService service = AppContext.clientService();
		if (service.deleteClient(agentId(), selected.getClientId())) {
			refresh();
			JOptionPane.showMessageDialog(this, service.getMessage(), "Clients", JOptionPane.INFORMATION_MESSAGE);
		} else {
			JOptionPane.showMessageDialog(this, service.getMessage(), "Clients", JOptionPane.WARNING_MESSAGE);
		}
	}

	private void findMatches() {
		Client selected = getSelected();
		if (selected != null) {
			MatchesDialog dialog = new MatchesDialog();
			dialog.setClient(selected);
			dialog.setLocationRelativeTo(SwingUtilities.getWindowAncestor(this));
			dialog.setVisible(true);
		}
	}
}
