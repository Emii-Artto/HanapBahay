package dash;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.TableModelEvent;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;

/**
 * A table in the dark style: quiet header, padded cells and thin lines between rows.
 * A column named "Status" is drawn as a colored badge automatically.
 * setEmptyMessage(...) shows an icon and two lines of text while the table has no rows.
 * dimUntilSelected(...) fades buttons such as Edit and Delete until a row is selected.
 * AppTable IS-A JTable (shows in WindowBuilder).
 */
public class AppTable extends JTable {

	private static final long serialVersionUID = 1L;
	private StatusRenderer statusRenderer = new StatusRenderer();
	private String emptyIcon = "";
	private String emptyTitle = "";
	private String emptyHint = "";
	private AppButton[] selectionButtons; // faded while no row is selected

	public AppTable() {
		setRowHeight(40);
		setFont(Theme.BODY);
		setForeground(Theme.WHITE);
		setBackground(Theme.DARK);
		setSelectionBackground(Theme.GOLD_DARK);
		setSelectionForeground(Theme.WHITE);
		setGridColor(Theme.LINE);
		setShowVerticalLines(false);
		setShowHorizontalLines(true);
		setIntercellSpacing(new Dimension(0, 1));
		setFillsViewportHeight(true);

		// every normal cell gets some space on the left and right
		setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
					boolean focus, int row, int column) {
				super.getTableCellRendererComponent(table, value, selected, focus, row, column);
				setBorder(new EmptyBorder(0, 12, 0, 12));
				return this;
			}
		});

		JTableHeader header = getTableHeader();
		header.setReorderingAllowed(false);
		header.setPreferredSize(new Dimension(0, 36));
		header.setDefaultRenderer(new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
					boolean focus, int row, int column) {
				super.getTableCellRendererComponent(table, value, selected, focus, row, column);
				setText(value == null ? "" : value.toString().toUpperCase());
				setBackground(Theme.CARD);
				setForeground(Theme.MUTED);
				setFont(Theme.SMALL_BOLD);
				setHorizontalAlignment(SwingConstants.LEFT);
				setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.LINE),
						new EmptyBorder(0, 12, 0, 12)));
				return this;
			}
		});
	}

	/** What the empty table says, e.g. (NavIcon.VIEWING, "No viewings yet", "Click Schedule viewing ..."). */
	public void setEmptyMessage(String iconType, String title, String hint) {
		emptyIcon = iconType == null ? "" : iconType;
		emptyTitle = title == null ? "" : title;
		emptyHint = hint == null ? "" : hint;
		repaint();
	}

	public String getEmptyTitle() {
		return emptyTitle;
	}

	/** These buttons look faded until the user selects a row (they can still be clicked). */
	public void dimUntilSelected(AppButton[] buttons) {
		selectionButtons = buttons;
		updateDimmedButtons();
	}

	/** Gives the column with this name a preferred width (the table still fills its space). */
	public void setColumnWidth(String columnName, int width) {
		for (int i = 0; i < getColumnCount(); i++) {
			if (getColumnName(i).equals(columnName)) {
				getColumnModel().getColumn(i).setPreferredWidth(width);
			}
		}
	}

	private void updateDimmedButtons() {
		if (selectionButtons == null) {
			return;
		}
		boolean noneSelected = getSelectedRow() < 0;
		for (int i = 0; i < selectionButtons.length; i++) {
			selectionButtons[i].setDimmed(noneSelected);
		}
	}

	// POLYMORPHISM (overriding): JTable calls these when the selection or the rows change
	@Override
	public void valueChanged(ListSelectionEvent e) {
		super.valueChanged(e);
		updateDimmedButtons();
	}

	@Override
	public void tableChanged(TableModelEvent e) {
		super.tableChanged(e);
		updateDimmedButtons();
	}

	// POLYMORPHISM (overriding): the "Status" column uses the badge renderer
	@Override
	public TableCellRenderer getCellRenderer(int row, int column) {
		if ("Status".equals(getColumnName(column))) {
			return statusRenderer;
		}
		return super.getCellRenderer(row, column);
	}

	// POLYMORPHISM (overriding): draw the rows, then the empty message if there are none
	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);
		if (getRowCount() > 0 || emptyTitle.isEmpty()) {
			return;
		}
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		Rectangle area = getVisibleRect();
		int middle = area.y + area.height / 2;
		if (!emptyIcon.isEmpty()) {
			new NavIcon(emptyIcon, 28, Theme.GOLD).paintIcon(this, g2, area.x + (area.width - 28) / 2, middle - 46);
		}
		g2.setFont(Theme.BODY_BOLD);
		g2.setColor(Theme.WHITE);
		FontMetrics fm = g2.getFontMetrics();
		g2.drawString(emptyTitle, area.x + (area.width - fm.stringWidth(emptyTitle)) / 2, middle);
		g2.setFont(Theme.BODY);
		g2.setColor(Theme.MUTED);
		fm = g2.getFontMetrics();
		g2.drawString(emptyHint, area.x + (area.width - fm.stringWidth(emptyHint)) / 2, middle + 22);
		g2.dispose();
	}
}
