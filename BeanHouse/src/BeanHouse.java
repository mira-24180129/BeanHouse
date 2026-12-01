import java.awt.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class BeanHouse extends JFrame {
    private final MenuStore store;
    private final JTextField name = new JTextField(18);
    private final JTextField price = new JTextField(6);
    private final JComboBox<String> category = new JComboBox<>(new String[] { "Coffee", "Tea", "Bakery" });
    private final JButton add = new JButton("Add item");
    private final JButton delete = new JButton("Delete selected");
    private final JButton refresh = new JButton("Refresh");
    private final JLabel status = new JLabel(" ");
    private final DefaultTableModel model = new DefaultTableModel(
            new String[] { "ID", "Product", "Category", "Price (EUR)" }, 0) {
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    BeanHouse(MenuStore store, boolean demo) {
        super("Bean House Coffee | Menu manager");
        this.store = store;
        JPanel layout = new JPanel(new BorderLayout(8, 12));
        layout.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        setContentPane(layout);
        JPanel header = new JPanel(new GridLayout(0, 1, 0, 4));
        JLabel title = new JLabel("Bean House Coffee");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 24f));
        header.add(title);
        header.add(new JLabel(demo ? "Demo menu | Changes last for this session" : "Menu inventory | SQL Server"));
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.add(new JLabel("Product"));
        form.add(name);
        form.add(category);
        form.add(new JLabel("EUR"));
        form.add(price);
        form.add(add);
        header.add(form);
        layout.add(header, BorderLayout.NORTH);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(26);
        layout.add(new JScrollPane(table), BorderLayout.CENTER);
        JPanel footer = new JPanel(new BorderLayout());
        JPanel actions = new JPanel();
        JButton about = new JButton("About");
        about.addActionListener(event -> JOptionPane.showMessageDialog(
                this,
                "Name: Mira Nikolova\nGroup number: 1364\nFaculty number: 24180129",
                "About Bean House Coffee",
                JOptionPane.INFORMATION_MESSAGE));
        actions.add(about);
        actions.add(refresh);
        actions.add(delete);
        footer.add(status, BorderLayout.CENTER);
        footer.add(actions, BorderLayout.EAST);
        layout.add(footer, BorderLayout.SOUTH);
        refresh.addActionListener(event -> runTask(() -> {
        }, "Menu refreshed."));
        add.addActionListener(event -> addItem());
        delete.addActionListener(event -> deleteSelected());
        getRootPane().setDefaultButton(add);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pack();
        setLocationByPlatform(true);
        runTask(() -> {
        }, "Menu loaded.");
    }

    static BigDecimal parsePrice(String input) {
        String value = input.trim().replace(',', '.');
        if (!value.matches("[0-9]{1,6}([.][0-9]{1,2})?"))
            throw new IllegalArgumentException("Enter a price up to 999999.99 with at most two decimal places.");
        BigDecimal amount = new BigDecimal(value).setScale(2);
        if (amount.signum() == 0)
            throw new IllegalArgumentException("Enter a price greater than zero.");
        return amount;
    }

    private void addItem() {
        String product = name.getText().trim();
        if (product.isEmpty() || product.length() > 80) {
            status.setText("Enter a product name of 1 to 80 characters.");
            name.requestFocusInWindow();
            return;
        }
        try {
            BigDecimal amount = parsePrice(price.getText());
            String group = (String) category.getSelectedItem();
            runTask(() -> store.add(product, group, amount), "Item added.");
        } catch (IllegalArgumentException ex) {
            status.setText(ex.getMessage());
            price.requestFocusInWindow();
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            status.setText("Select a row first.");
            return;
        }
        int id = (Integer) model.getValueAt(row, 0);
        int choice = JOptionPane.showConfirmDialog(this, "Delete " + model.getValueAt(row, 1) + "?",
                "Remove item", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION)
            runTask(() -> store.delete(id), "Item deleted.");
    }

    interface DatabaseAction {
        void run() throws java.sql.SQLException;
    }

    // JDBC runs in the background. Swing updates the table on the event thread.
    private void runTask(DatabaseAction action, String success) {
        setBusy(true);
        status.setText("Loading...");
        new SwingWorker<List<Product>, Void>() {
            protected List<Product> doInBackground() throws Exception {
                action.run();
                return store.list();
            }

            protected void done() {
                try {
                    List<Product> products = get();
                    model.setRowCount(0);
                    for (Product item : products)
                        model.addRow(new Object[] { item.id(), item.name(), item.category(), item.price() });
                    status.setText(success + "  Items: " + products.size());
                } catch (ExecutionException ex) {
                    status.setText("Refresh to check the current menu.");
                    JOptionPane.showMessageDialog(BeanHouse.this, ex.getCause().getMessage(),
                            "Menu operation failed", JOptionPane.ERROR_MESSAGE);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    status.setText("Operation interrupted.");
                } finally {
                    setBusy(false);
                }
            }
        }.execute();
    }

    private void setBusy(boolean busy) {
        add.setEnabled(!busy);
        refresh.setEnabled(!busy);
        delete.setEnabled(!busy);
    }

    public static void main(String[] args) {
        String url = System.getenv("BEAN_DB_URL");
        boolean demo = url == null || url.isBlank();
        SwingUtilities.invokeLater(() -> new BeanHouse(demo ? new DemoStore() : new SqlStore(), demo).setVisible(true));
    }
}

// cd "$HOME\Downloads\BeanHouse\BeanHouse"
// javac -d out src/BeanHouse.java src/MenuStore.java
// java "-Djava.library.path=lib" -cp "out;lib/*" BeanHouse