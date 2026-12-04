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
import javax.swing.border.EmptyBorder;

import hanapbahay.AppContext;
import model.Agent;
import model.Client;
import model.Property;
import model.Viewing;
import service.ReportGenerator;
import service.ViewingService;

/**
 * 3.1.4 Viewing Appointment Scheduling: schedule visits and mark them Completed or
 * Cancelled. A property cannot get two viewings at the same date and time (5.3.5).
 */
public class ViewingPanel extends JPanel implements DashboardSection {

	private static final long serialVersionUID = 1L;
	private Agent agent;
	private ArrayList<Viewing> shown = new ArrayList<Viewing>();
	private AppComboBox<String> cboStatus;
	private JLabel lblResult;
	private AppTable table;
	private ReadOnlyTableModel tableModel;

	public ViewingPanel() {
		setBackground(Theme.DARK);
		setBorder(new EmptyBorder(18, 24, 18, 24));
		setLayout(new BorderLayout(0, 14));

		// ---- toolbar: the filter on the left, the actions on the right ----
		JPanel pnlToolbar = new JPanel();
		pnlToolbar.setOpaque(false);
		add(pnlToolbar, BorderLayout.NORTH);
		pnlToolbar.setLayout(new BorderLayout(12, 0));

		JPanel pnlFilter = new JPanel();
		pnlFilter.setOpaque(false);
		pnlToolbar.add(pnlFilter, BorderLayout.CENTER);
		pnlFilter.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 0));

		pnlFilter.add(new CaptionLabel("Show"));

		cboStatus = new AppComboBox<String>();
		cboStatus.addItem("All");
		cboStatus.addItem("Scheduled");
		cboStatus.addItem("Completed");
		cboStatus.addItem("Cancelled");
		cboStatus.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				if (agent != null) {
					refresh();
				}
			}
		});
		pnlFilter.add(cboStatus);

		lblResult = new JLabel(" ");
		lblResult.setFont(Theme.BODY);
		lblResult.setForeground(Theme.MUTED);
		pnlFilter.add(lblResult);

		JPanel pnlButtons = new JPanel();
		pnlButtons.setOpaque(false);
		pnlToolbar.add(pnlButtons, BorderLayout.EAST);
		pnlButtons.setLayout(new FlowLayout(FlowLayout.RIGHT, 8, 0));

		AppButton btnCompleted = new AppButton("Mark completed", NavIcon.CHECK);
		btnCompleted.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				changeStatus(Viewing.COMPLETED);
			}
		});
		pnlButtons.add(btnCompleted);

		AppButton btnCancelled = new AppButton("Mark cancelled", NavIcon.CLOSE);
		btnCancelled.setForeground(Theme.RED);
		btnCancelled.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				changeStatus(Viewing.CANCELLED);
			}
		});
		pnlButtons.add(btnCancelled);

		AppButton btnDelete = new AppButton("Delete", NavIcon.DELETE);
		btnDelete.setForeground(Theme.RED);
		btnDelete.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				deleteSelected();
			}
		});
		pnlButtons.add(btnDelete);

		AppButton btnSchedule = new AppButton("Schedule viewing");
		btnSchedule.setIcon(new NavIcon(NavIcon.PLUS));
		btnSchedule.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				openForm();
			}
		});
		pnlButtons.add(btnSchedule);

		AppScrollPane scrollTable = new AppScrollPane();
		add(scrollTable, BorderLayout.CENTER);

		table = new AppTable();
		tableModel = new ReadOnlyTableModel(
				new String[] { "Date", "Time", "Client", "Property", "Payment Plan", "Status" });
		table.setModel(tableModel);
		table.dimUntilSelected(new AppButton[] { btnCompleted, btnCancelled, btnDelete });
		scrollTable.setViewportView(table);
	}

	@Override
	public String getPageSubtitle() {
		return "Property visits with your buyers";
	}

	@Override
	public void setAgent(Agent agent) {
		this.agent = agent;
	}

	@Override
	public String getPageTitle() {
		return "Viewing Schedule";
	}

	private int agentId() {
		return agent == null ? 0 : agent.getAgentId();
	}

	@Override
	public void refresh() {
		String filter = (String) cboStatus.getSelectedItem();
		ArrayList<Viewing> all = AppContext.viewingService().getViewings(agentId());
		ArrayList<Client> clients = AppContext.clientService().getClients(agentId());
		ArrayList<Property> properties = AppContext.propertyService().getListings(agentId());

		shown = new ArrayList<Viewing>();
		tableModel.setRowCount(0);
		for (Viewing v : all) {
			String status = ReportGenerator.titleCase(v.getStatus());
			if (!"All".equals(filter) && !filter.equals(status)) {
				continue;
			}
			shown.add(v);
			tableModel.addRow(new Object[] { v.getViewingDate(), v.getViewingTime(),
					ReportGenerator.clientName(clients, v.getClientId()),
					ReportGenerator.propertyTitle(properties, v.getPropertyId()),
					ReportGenerator.clientPayment(clients, v.getClientId()), status });
		}
		lblResult.setText(shown.size() + (shown.size() == 1 ? " viewing" : " viewings"));
		if ("All".equals(filter)) {
			table.setEmptyMessage(NavIcon.VIEWING, "No viewings yet", "Click Schedule viewing to book a visit for a client.");
		} else {
			table.setEmptyMessage(NavIcon.VIEWING, "No " + filter.toLowerCase() + " viewings",
					"Choose All in Show to see every viewing.");
		}
	}

	private void changeStatus(String newStatus) {
		int row = table.getSelectedRow();
		if (row < 0) {
			JOptionPane.showMessageDialog(this, "Please select a viewing in the table first.", getPageTitle(),
					JOptionPane.WARNING_MESSAGE);
			return;
		}
		ViewingService service = AppContext.viewingService();
		if (service.updateStatus(agentId(), shown.get(row).getViewingId(), newStatus)) {
			refresh();
		} else {
			JOptionPane.showMessageDialog(this, service.getMessage(), getPageTitle(), JOptionPane.WARNING_MESSAGE);
		}
	}

	/**
	 * Deletes the selected viewing, but only after a second check: the agent must answer
	 * "Yes, delete it" in a confirm box. "No, keep it" is the default, so pressing Enter is safe.
	 */
	private void deleteSelected() {
		int row = table.getSelectedRow();
		if (row < 0) {
			JOptionPane.showMessageDialog(this, "Please select a viewing in the table first.", getPageTitle(),
					JOptionPane.WARNING_MESSAGE);
			return;
		}
		Viewing selected = shown.get(row);
		String question = "Do you really want to delete this viewing?\n\n"
				+ "Client:  " + tableModel.getValueAt(row, 2) + "\n"
				+ "Property:  " + tableModel.getValueAt(row, 3) + "\n"
				+ "Date and time:  " + selected.getViewingDate() + " at " + selected.getViewingTime() + "\n"
				+ "Status:  " + tableModel.getValueAt(row, 5) + "\n\n"
				+ "This cannot be undone.";
		String[] choices = { "Yes, delete it", "No, keep it" };
		int answer = JOptionPane.showOptionDialog(this, question, "Delete Viewing", JOptionPane.YES_NO_OPTION,
				JOptionPane.WARNING_MESSAGE, null, choices, choices[1]);
		if (answer != 0) { // 0 = "Yes, delete it"; "No" or closing the box keeps the viewing
			return;
		}
		ViewingService service = AppContext.viewingService();
		if (service.deleteViewing(agentId(), selected.getViewingId())) {
			refresh();
			JOptionPane.showMessageDialog(this, service.getMessage(), getPageTitle(), JOptionPane.INFORMATION_MESSAGE);
		} else {
			JOptionPane.showMessageDialog(this, service.getMessage(), getPageTitle(), JOptionPane.WARNING_MESSAGE);
		}
	}

	private void openForm() {
		ViewingFormDialog form = new ViewingFormDialog();
		if (!form.load(agentId())) { // no clients or no properties yet
			JOptionPane.showMessageDialog(this, form.getProblem(), getPageTitle(), JOptionPane.WARNING_MESSAGE);
			return;
		}
		form.setLocationRelativeTo(SwingUtilities.getWindowAncestor(this));
		form.setVisible(true);
		if (form.wasSaved()) {
			refresh();
		}
	}
}
