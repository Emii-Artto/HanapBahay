package dash;

import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.util.ArrayList;

import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.filechooser.FileNameExtensionFilter;

import hanapbahay.AppContext;
import model.PaymentMethod;
import model.Property;
import service.PropertyService;
import service.ReportGenerator;

/**
 * The Add / Edit Property form (3.1.1 and 3.1.2), with a file chooser for up to 4 photos.
 * PropertyService checks every field (5.3.1, 5.3.2, 5.3.4); if something is wrong the form
 * stays open with a message, so nothing typed is lost.
 */
public class PropertyFormDialog extends JDialog {

	private static final long serialVersionUID = 1L;
	private final JPanel contentPanel = new JPanel();
	private AppTextField txtTitle;
	private AppComboBox<String> cboType;
	private AppComboBox<String> cboSubtype;
	private AppTextField txtDeveloper;
	private AppTextField txtLocation;
	private AppTextField txtPrice;
	private AppTextField txtLotArea;
	private AppTextField txtFloorArea;
	private AppComboBox<String> cboStatus;
	private JLabel lblPhotos;
	private AppButton btnClearPhotos;
	private static File lastFolder; // the photo chooser opens where the last photos were
	private ArrayList<PaymentMethod> paymentMethods = new ArrayList<PaymentMethod>(); // one per tick box
	private ArrayList<JCheckBox> paymentBoxes = new ArrayList<JCheckBox>();

	private int agentId;
	private Property editing; // null when adding
	private ArrayList<File> chosenPhotos; // null = keep the current photos
	private boolean saved = false;

	public PropertyFormDialog() {
		setTitle("Add Property");
		setModal(true);
		setResizable(false);
		setBounds(100, 100, 520, 622);
		contentPanel.setBackground(Theme.PANEL);
		setContentPane(contentPanel);
		contentPanel.setLayout(null);

		CaptionLabel lblTitle = new CaptionLabel("Title *");
		lblTitle.setBounds(24, 18, 456, 16);
		contentPanel.add(lblTitle);

		txtTitle = new AppTextField();
		txtTitle.setBounds(24, 36, 456, 34);
		contentPanel.add(txtTitle);

		CaptionLabel lblType = new CaptionLabel("Property type *");
		lblType.setBounds(24, 82, 220, 16);
		contentPanel.add(lblType);

		cboType = new AppComboBox<String>();
		cboType.addItem(Property.HOUSE_AND_LOT);
		cboType.addItem(Property.VACANT_LOT);
		cboType.addItem(Property.CONDOMINIUM);
		cboType.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				typeChanged();
			}
		});
		cboType.setBounds(24, 100, 220, 34);
		contentPanel.add(cboType);

		CaptionLabel lblSubtype = new CaptionLabel("Subtype *");
		lblSubtype.setBounds(260, 82, 220, 16);
		contentPanel.add(lblSubtype);

		cboSubtype = new AppComboBox<String>();
		cboSubtype.setBounds(260, 100, 220, 34);
		contentPanel.add(cboSubtype);

		CaptionLabel lblDeveloper = new CaptionLabel("Developer");
		lblDeveloper.setBounds(24, 146, 220, 16);
		contentPanel.add(lblDeveloper);

		txtDeveloper = new AppTextField();
		txtDeveloper.setBounds(24, 164, 220, 34);
		contentPanel.add(txtDeveloper);

		CaptionLabel lblLocation = new CaptionLabel("Location *");
		lblLocation.setBounds(260, 146, 220, 16);
		contentPanel.add(lblLocation);

		txtLocation = new AppTextField();
		txtLocation.setBounds(260, 164, 220, 34);
		contentPanel.add(txtLocation);

		CaptionLabel lblPrice = new CaptionLabel("Price (PHP) *");
		lblPrice.setBounds(24, 210, 220, 16);
		contentPanel.add(lblPrice);

		txtPrice = new AppTextField();
		txtPrice.setBounds(24, 228, 220, 34);
		contentPanel.add(txtPrice);

		CaptionLabel lblStatus = new CaptionLabel("Status *");
		lblStatus.setBounds(260, 210, 220, 16);
		contentPanel.add(lblStatus);

		cboStatus = new AppComboBox<String>();
		cboStatus.addItem("Available");
		cboStatus.addItem("Reserved");
		cboStatus.addItem("Sold");
		cboStatus.setBounds(260, 228, 220, 34);
		contentPanel.add(cboStatus);

		CaptionLabel lblLotArea = new CaptionLabel("Lot area (sqm)");
		lblLotArea.setBounds(24, 274, 220, 16);
		contentPanel.add(lblLotArea);

		txtLotArea = new AppTextField();
		txtLotArea.setBounds(24, 292, 220, 34);
		contentPanel.add(txtLotArea);

		CaptionLabel lblFloorArea = new CaptionLabel("Floor area (sqm)");
		lblFloorArea.setBounds(260, 274, 220, 16);
		contentPanel.add(lblFloorArea);

		txtFloorArea = new AppTextField();
		txtFloorArea.setBounds(260, 292, 220, 34);
		contentPanel.add(txtFloorArea);

		// which ways of paying the seller accepts (one tick box per payment method in the database)
		CaptionLabel lblPayment = new CaptionLabel("Payment options accepted *");
		lblPayment.setBounds(24, 340, 456, 16);
		contentPanel.add(lblPayment);

		JPanel pnlPayment = new JPanel();
		pnlPayment.setOpaque(false);
		pnlPayment.setBounds(20, 358, 460, 30);
		contentPanel.add(pnlPayment);
		pnlPayment.setLayout(new FlowLayout(FlowLayout.LEFT, 4, 4));

		for (PaymentMethod method : AppContext.dealService().getPaymentMethods()) {
			JCheckBox chkMethod = new JCheckBox(method.getMethodName());
			chkMethod.setFont(Theme.BODY);
			chkMethod.setForeground(Theme.WHITE);
			chkMethod.setOpaque(false);
			chkMethod.setFocusPainted(false);
			chkMethod.setToolTipText(method.getDescription());
			pnlPayment.add(chkMethod);
			paymentMethods.add(method);
			paymentBoxes.add(chkMethod);
		}

		CaptionLabel lblPhotoCaption = new CaptionLabel("Photos (max 4, click again to add more)");
		lblPhotoCaption.setBounds(24, 402, 456, 16);
		contentPanel.add(lblPhotoCaption);

		AppButton btnChoosePhotos = new AppButton("Choose photos...", NavIcon.PHOTO);
		btnChoosePhotos.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				choosePhotos();
			}
		});
		btnChoosePhotos.setBounds(24, 422, 170, 36);
		contentPanel.add(btnChoosePhotos);

		lblPhotos = new JLabel("No photos chosen");
		lblPhotos.setFont(Theme.BODY);
		lblPhotos.setForeground(Theme.MUTED);
		lblPhotos.setBounds(206, 422, 192, 36);
		contentPanel.add(lblPhotos);

		btnClearPhotos = new AppButton("Clear", Theme.GRAY);
		btnClearPhotos.setToolTipText("Remove the chosen photos and start again");
		btnClearPhotos.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				clearPhotos();
			}
		});
		btnClearPhotos.setBounds(406, 422, 74, 36);
		btnClearPhotos.setVisible(false); // shown once photos are chosen
		contentPanel.add(btnClearPhotos);

		JLabel lblRequired = new JLabel("Fields with * are required.");
		lblRequired.setFont(Theme.SMALL);
		lblRequired.setForeground(Theme.MUTED);
		lblRequired.setBounds(24, 476, 456, 16);
		contentPanel.add(lblRequired);

		AppButton btnCancel = new AppButton("Cancel", Theme.GRAY);
		btnCancel.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				dispose();
			}
		});
		btnCancel.setBounds(274, 518, 98, 40);
		contentPanel.add(btnCancel);

		AppButton btnSave = new AppButton("Save");
		btnSave.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				save();
			}
		});
		btnSave.setBounds(382, 518, 98, 40);
		contentPanel.add(btnSave);

		typeChanged();
	}

	/** The payment methods whose boxes are ticked. */
	private ArrayList<PaymentMethod> getTickedPayments() {
		ArrayList<PaymentMethod> ticked = new ArrayList<PaymentMethod>();
		for (int i = 0; i < paymentBoxes.size(); i++) {
			if (paymentBoxes.get(i).isSelected()) {
				ticked.add(paymentMethods.get(i));
			}
		}
		return ticked;
	}

	public void setAgentId(int agentId) {
		this.agentId = agentId;
	}

	/** Edit mode: fills the form with this property. */
	public void setProperty(Property property) {
		editing = property;
		setTitle("Edit Property");
		txtTitle.setText(property.getTitle());
		cboType.setSelectedItem(property.getPropertyType());
		typeChanged();
		cboSubtype.setSelectedItem(property.getSubtype());
		txtDeveloper.setText(property.getDeveloper());
		txtLocation.setText(property.getLocation());
		txtPrice.setText(String.format("%.2f", property.getPrice()));
		txtLotArea.setText(String.format("%.2f", property.getLotArea()));
		txtFloorArea.setText(String.format("%.2f", property.getFloorArea()));
		cboStatus.setSelectedItem(ReportGenerator.titleCase(property.getStatus()));
		for (int i = 0; i < paymentBoxes.size(); i++) {
			// tick the methods this property already accepts
			boolean accepted = false;
			for (PaymentMethod option : property.getPaymentOptions()) {
				if (option.getPaymentMethodId() == paymentMethods.get(i).getPaymentMethodId()) {
					accepted = true;
				}
			}
			paymentBoxes.get(i).setSelected(accepted);
		}
		lblPhotos.setText("Keeping the current " + property.getPhotos().size() + " photo(s)");
	}

	// the subtype list depends on the type; fields that do not apply are switched off
	private void typeChanged() {
		String type = (String) cboType.getSelectedItem();
		cboSubtype.removeAllItems();
		String[] subtypes = PropertyService.getSubtypes(type);
		for (int i = 0; i < subtypes.length; i++) {
			cboSubtype.addItem(subtypes[i]);
		}
		txtLotArea.setEnabled(!Property.CONDOMINIUM.equals(type)); // a condo unit has no lot
		txtFloorArea.setEnabled(!Property.VACANT_LOT.equals(type)); // a vacant lot has no building
	}

	/**
	 * Adds photos to the list. Hold Ctrl to pick several at once, or click the button again
	 * to add more from another folder, up to Property.MAX_PHOTOS (4).
	 */
	private void choosePhotos() {
		int already = chosenPhotos == null ? 0 : chosenPhotos.size();
		if (already >= Property.MAX_PHOTOS) {
			JOptionPane.showMessageDialog(this, "You already chose " + Property.MAX_PHOTOS
					+ " photos, the most a property can have.\nClick Clear to choose different ones.", getTitle(),
					JOptionPane.WARNING_MESSAGE);
			return;
		}
		int room = Property.MAX_PHOTOS - already;
		JFileChooser chooser = new JFileChooser(lastFolder);
		chooser.setDialogTitle("Choose up to " + room + " more photo(s) - hold Ctrl to pick several");
		chooser.setMultiSelectionEnabled(true);
		chooser.setFileFilter(new FileNameExtensionFilter("Images (JPG, PNG, GIF, BMP)", "jpg", "jpeg", "png", "gif",
				"bmp"));
		if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
			return;
		}
		File[] files = chooser.getSelectedFiles();
		if (files.length == 0) {
			return;
		}
		lastFolder = files[0].getParentFile();
		if (files.length > room) {
			JOptionPane.showMessageDialog(this, "You picked " + files.length + " photos, but only " + room
					+ " more can be added (max " + Property.MAX_PHOTOS + ").\nPlease pick fewer photos.", getTitle(),
					JOptionPane.WARNING_MESSAGE);
			return;
		}
		if (chosenPhotos == null) {
			chosenPhotos = new ArrayList<File>();
		}
		for (int i = 0; i < files.length; i++) {
			if (!chosenPhotos.contains(files[i])) { // the same file twice is added once
				chosenPhotos.add(files[i]);
			}
		}
		showChosenPhotos();
	}

	// "2 of 4 photos chosen", with the file names in the tooltip
	private void showChosenPhotos() {
		String names = "";
		for (int i = 0; i < chosenPhotos.size(); i++) {
			names += (i == 0 ? "" : ", ") + chosenPhotos.get(i).getName();
		}
		lblPhotos.setText(chosenPhotos.size() + " of " + Property.MAX_PHOTOS + " photos chosen");
		lblPhotos.setToolTipText(names + (editing == null ? "" : " (replaces the old photos)"));
		btnClearPhotos.setVisible(true);
	}

	// back to no new photos (when editing: keep the current photos)
	private void clearPhotos() {
		chosenPhotos = null;
		lblPhotos.setToolTipText(null);
		btnClearPhotos.setVisible(false);
		if (editing == null) {
			lblPhotos.setText("No photos chosen");
		} else {
			lblPhotos.setText("Keeping the current " + editing.getPhotos().size() + " photo(s)");
		}
	}

	private void save() {
		PropertyService service = AppContext.propertyService();
		boolean ok;
		if (editing == null) {
			ok = service.addProperty(agentId, txtTitle.getText(), (String) cboType.getSelectedItem(),
					(String) cboSubtype.getSelectedItem(), txtDeveloper.getText(), txtLocation.getText(),
					txtPrice.getText(), txtLotArea.getText(), txtFloorArea.getText(),
					(String) cboStatus.getSelectedItem(), getTickedPayments(), chosenPhotos);
		} else {
			ok = service.updateProperty(agentId, editing.getPropertyId(), txtTitle.getText(),
					(String) cboType.getSelectedItem(), (String) cboSubtype.getSelectedItem(), txtDeveloper.getText(),
					txtLocation.getText(), txtPrice.getText(), txtLotArea.getText(), txtFloorArea.getText(),
					(String) cboStatus.getSelectedItem(), getTickedPayments(), chosenPhotos);
		}
		if (ok) {
			saved = true;
			JOptionPane.showMessageDialog(this, service.getMessage(), getTitle(), JOptionPane.INFORMATION_MESSAGE);
			dispose();
		} else {
			JOptionPane.showMessageDialog(this, service.getMessage(), getTitle(), JOptionPane.WARNING_MESSAGE);
		}
	}

	public boolean wasSaved() {
		return saved;
	}
}
