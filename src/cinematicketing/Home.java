package cinematicketing;

import javax.swing.* ;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.* ;
import java.awt.event.* ;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class Home {

    public static void main(String[] args) {
    	RedWindow window = new RedWindow() ;
    	
    	window.MainWindow() ;
    
    }
}

class RedWindow extends JFrame {

    // ---- SHARED DATA ----
    public int ticketPrice = 0;
    public int seatCount = 0;
    public int foodTotal = 0;
    public String selectedMovieTitle = "";
    public BasketItem movieItem; 
    public int selectedSeatsCount = 0; 
    public FoodMenuPanel foodMenuPanel; 
    public AdminPanel adminPanel;


    public Color darkRed = new Color(128,0,0);
    public Color activeRed = new Color(200,40,30);
    
    //SHARED DATA 
   public String bookedDate = "";
   public String bookedTime = "";
   public String bookedCinema = "";
   public String customerName = "";      
   public String customerContact = "";   


    // NAV BUTTONS
    public JButton b1,b2,b3,b4,otb;

    // CARD SYSTEM
    public JPanel contentPanel;
    CardLayout card;

    // PANELS
    HomePanel homePanel;
    MoviesPanel moviesPanel;
    BookAppointmentPanel bookPanel;
    SelectsSeatsPanel seatsPanel;
    MovieDetailsPanel detailsPanel;

    public void MainWindow() {

        setTitle("Cinema Ticketing System");
        setSize(810,537);
        setLayout(null);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        
        adminPanel = new AdminPanel(); 
        
        createTopPanel();
        createContentPanel();

        setVisible(true);
    }

    private void createTopPanel() {

        JPanel top = new JPanel(null);
        top.setBounds(0,0,800,50);
        top.setBackground(Color.WHITE);
        add(top);

        b1 = navButton("1. Home",0);
        b2 = navButton("2. Movies",200);
        b3 = navButton("3. Booking",400);
        b4 = navButton("4. Seats",600);
        
        b2.setEnabled(false);   
        b3.setEnabled(false);  
        b4.setEnabled(false);  

        top.add(b1);
        top.add(b2);
        top.add(b3);
        top.add(b4);

        b1.addActionListener(e -> show("home", b1));
        b2.addActionListener(e -> show("movies", b2));
        b3.addActionListener(e -> show("book", b3));
        b4.addActionListener(e -> show("seats", b4));
    }

    private JButton navButton(String text, int x) {
        JButton b = new JButton(text);
        b.setBounds(x,0,200,50);
        b.setFocusPainted(false);
        b.setBackground(Color.WHITE);
        b.setForeground(darkRed);
        return b;
    }

    private void createContentPanel() {

        card = new CardLayout();
        contentPanel = new JPanel(card);
        contentPanel.setBounds(0,50,800,450);
        add(contentPanel);

        homePanel = new HomePanel(this);
        moviesPanel = new MoviesPanel(this);
        bookPanel = new BookAppointmentPanel(this);
        seatsPanel = new SelectsSeatsPanel(this);
        foodMenuPanel = new FoodMenuPanel(this); 

        contentPanel.add(homePanel,"home");
        contentPanel.add(moviesPanel,"movies");
        contentPanel.add(bookPanel,"book");
        contentPanel.add(seatsPanel,"seats");
        contentPanel.add(foodMenuPanel,"food"); 
    }


    public void show(String name, JButton btn) {
        setActive(btn);
        card.show(contentPanel, name);
    }

    public void setActive(JButton btn) {
        JButton[] all = {b1,b2,b3,b4};
        for (JButton b : all) {
            if (b == btn) {
                b.setBackground(activeRed);
                b.setForeground(Color.WHITE);
            } else {
                b.setBackground(Color.WHITE);
                b.setForeground(darkRed);
            }
        }
    }
    
    public JPanel MoviePosters(String imagePath, int x, int y) {
        JPanel card = new JPanel();
        card.setLayout(new BorderLayout());
        card.setBounds(x, y, 200, 300);   
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createLineBorder(Color.BLACK, 4));

        ImageIcon icon = new ImageIcon(imagePath);
        Image scaled = icon.getImage().getScaledInstance(200, 300, Image.SCALE_SMOOTH);
        JLabel imgLabel = new JLabel(new ImageIcon(scaled));
        card.add(imgLabel);

        card.setCursor(new Cursor(Cursor.HAND_CURSOR));
        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                new MovieDetailsPanel(RedWindow.this, imagePath, new ImageIcon(scaled));
            }
        });

        return card;
    }
    
    
    public void updateMovieBasketItem(String movieTitle) {
        if (movieItem != null) {
            movieItem.updateItemName(movieTitle);
        }

    }
    
}

class BasketItem {
    public JLabel nameLabel, qtyLabel, totalLabel; 
    public int unitPrice;
    public int quantity = 0;
    
    public BasketItem(JPanel parent, int x, int y, String itemName, int price) {
        this.unitPrice = price;
        nameLabel = new JLabel("<html>" + itemName + "</html>");
        nameLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        nameLabel.setForeground(Color.WHITE);
        nameLabel.setBounds(x, y, 130, 50);
        parent.add(nameLabel);
        
        qtyLabel = new JLabel("0", SwingConstants.CENTER);
        qtyLabel.setFont(new Font("Arial", Font.BOLD, 16));
        qtyLabel.setForeground(Color.WHITE);
        qtyLabel.setBounds(x + 130, y + 10, 50, 30);
        parent.add(qtyLabel);
        
        totalLabel = new JLabel("0", SwingConstants.CENTER);
        totalLabel.setFont(new Font("Arial", Font.BOLD, 16));
        totalLabel.setForeground(Color.WHITE);
        totalLabel.setBounds(x + 190, y + 10, 60, 30);
        parent.add(totalLabel);
    }
    
    public void setQuantity(int qty) {
        this.quantity = qty;
        qtyLabel.setText(String.valueOf(quantity));
        totalLabel.setText(String.valueOf(quantity * unitPrice));
    }
    
    public int getTotal() {
        return quantity * unitPrice;
    }
    
    public void updateItemName(String newItemName) {
        nameLabel.setText("<html>" + newItemName + "</html>");
    }
}

class BookAppointmentPanel extends JPanel {

    RedWindow window;
    public int ticketPrice = 0;

    private JTextField nameField;
    private JTextField phoneField;
    private JComboBox<String> timeBox;
    private JComboBox<String> dateBox;
    private JComboBox<String> cinemaBox;

    // ----ERROR FLAGS----
    private boolean nameErrorShown = false;
    private boolean phoneErrorShown = false;

    public BookAppointmentPanel(RedWindow window) {
        this.window = window;
        setLayout(null);
        setBackground(window.darkRed);

        // -----Title-----
        JLabel title = new JLabel("Book Appointment", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setForeground(window.darkRed);
        title.setBackground(Color.WHITE);
        title.setOpaque(true);
        title.setBounds(150, 10, 500, 40);
        title.setBorder(BorderFactory.createLineBorder(Color.ORANGE, 4));
        add(title);

        // -----Outer Panel-----
        JPanel outerPanel = new JPanel();
        outerPanel.setLayout(null);
        outerPanel.setBackground(Color.WHITE);
        outerPanel.setBorder(BorderFactory.createLineBorder(Color.BLACK, 3));
        outerPanel.setBounds(150, 80, 500, 300);
        add(outerPanel);
        
        // -----Admin Button-----
        JButton adButton = new JButton("ADMIN");
        adButton.setFont(new Font("Arial", Font.BOLD, 16));
        adButton.setForeground(window.darkRed);
        adButton.setBackground(Color.ORANGE);
        adButton.setFocusPainted(false);
        adButton.setBorder(BorderFactory.createLineBorder(Color.WHITE, 4));
        adButton.setOpaque(true);
        adButton.setBounds(15, 100, 95, 35);
        add(adButton);

        
        adButton.addActionListener(e -> {   
            new LoginPanel(window);  
        });

        // -----Form Panel-----
        JPanel formPanel = new JPanel();
        formPanel.setLayout(null);
        formPanel.setBackground(Color.WHITE);
        formPanel.setBounds(40, 40, 420, 220);
        outerPanel.add(formPanel);

        //---Name Field---
        JLabel nameLabel = new JLabel("Name:");
        nameLabel.setBounds(10, 10, 150, 30);
        formPanel.add(nameLabel);
        nameField = new JTextField("");
        nameField.setBounds(150, 10, 200, 30);
        formPanel.add(nameField);

        // Smart validation for name
        nameField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();

                // Allow backspace/delete without errors
                if (c == '\b' || c == '\u007F') { 
                    nameErrorShown = false; // reset error when user deletes
                    return; 
                }

                boolean invalid = !Character.isLetter(c) && c != ' ';

                if (invalid) {
                    e.consume(); // block input
                    // Only show dialog if it hasn’t been shown for this mistake yet
                    if (!nameErrorShown) {
                        showDialog(nameField, "Only letters and spaces are allowed in Name.", "Invalid Character");
                        nameErrorShown = true;
                    }
                } else {
                    nameErrorShown = false; // reset flag when user types a valid char
                }
            }
        });


        //----Phone Field----
        JLabel phoneLabel = new JLabel("Phone Number:");
        phoneLabel.setBounds(10, 50, 150, 30);
        formPanel.add(phoneLabel);
        phoneField = new JTextField("");
        phoneField.setBounds(150, 50, 200, 30);
        formPanel.add(phoneField);

        // Smart validation for phone
        phoneField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                String text = phoneField.getText();

                // Allow backspace/delete
                if (c == '\b' || c == '\u007F') {
                    phoneErrorShown = false; // reset flag
                    return;
                }

                boolean invalid = false;
                String message = "";

                if (!Character.isDigit(c)) {
                    invalid = true;
                    message = "Only numbers are allowed.";
                } else if (text.length() >= 11) {
                    invalid = true;
                    message = "Phone number cannot exceed 11 digits.";
                } else if (text.length() == 0 && c != '0') {
                    invalid = true;
                    message = "Phone number must start with 09.";
                } else if (text.length() == 1 && text.charAt(0) == '0' && c != '9') {
                    invalid = true;
                    message = "Phone number must start with 09.";
                }

                if (invalid) {
                    e.consume();
                    if (!phoneErrorShown) {
                        showDialog(phoneField, message, "Invalid Phone Number");
                        phoneErrorShown = true;
                    }
                } else {
                    phoneErrorShown = false; // reset flag after valid char
                }
            }
        });


        // Time/Schedule
        JLabel timeLabel = new JLabel("Time/Schedule:");
        timeLabel.setBounds(10, 90, 150, 30);
        formPanel.add(timeLabel);
        String[] times = {"10:00 AM", "1:00 PM", "4:00 PM", "7:00 PM"};
        timeBox = new JComboBox<>(times);
        timeBox.setBounds(159, 90, 200, 30);
        timeBox.setSelectedItem(null);
        formPanel.add(timeBox);

        // Date
        JLabel dateLabel = new JLabel("Select Available Date/s:");
        dateLabel.setBounds(10, 130, 200, 30);
        formPanel.add(dateLabel);
        String[] dates = {"January 19, 2026", "January 20, 2026", "January 21, 2026"};
        dateBox = new JComboBox<>(dates);
        dateBox.setBounds(200, 130, 150, 30);
        dateBox.setSelectedItem(null);
        formPanel.add(dateBox);

        // Cinema Number
        JLabel cinemaLabel = new JLabel("Cinema Number:");
        cinemaLabel.setBounds(10, 170, 150, 30);
        formPanel.add(cinemaLabel);
        String[] cinemas = {"Cinema 1 (250 pesos)", "Cinema 2 (300 pesos)", "Cinema 3 (150 pesos)"};
        cinemaBox = new JComboBox<>(cinemas);
        cinemaBox.setBounds(150, 170, 200, 30);
        cinemaBox.setSelectedItem(null);
        formPanel.add(cinemaBox);

        //------Ticket price logic------
        cinemaBox.addActionListener(e -> {
            String c = (String) cinemaBox.getSelectedItem();
            if (c != null) {
                if (c.contains("250")) window.ticketPrice = 250;
                else if (c.contains("300")) window.ticketPrice = 300;
                else if (c.contains("150")) window.ticketPrice = 150;
                
                if (window.movieItem != null) {
                    window.movieItem.unitPrice = window.ticketPrice;
                    window.movieItem.setQuantity(window.movieItem.quantity);
                }
            }
        });

        JButton bookButton = new JButton("PROCEED");
        bookButton.setFont(new Font("Arial", Font.BOLD, 16));
        bookButton.setForeground(Color.WHITE);
        bookButton.setBackground(Color.ORANGE);
        bookButton.setFocusPainted(false);
        bookButton.setBorder(BorderFactory.createLineBorder(window.darkRed, 4));
        bookButton.setBounds(150, 255, 200, 35);
        outerPanel.add(bookButton);

        bookButton.addActionListener(e -> {

            String name = nameField.getText().trim();
            String phone = phoneField.getText().trim();
            String time = (String) timeBox.getSelectedItem();
            String date = (String) dateBox.getSelectedItem();
            String cinema = (String) cinemaBox.getSelectedItem();

            if (name.isEmpty() || phone.isEmpty() ||
                time == null || date == null || cinema == null) {

                JOptionPane.showMessageDialog(
                    this,
                    "Please complete all fields!",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE
                );
                return;
            }
            window.customerName = name;
            window.customerContact = phone;
            window.bookedDate = date;
            window.bookedTime = time;
            window.bookedCinema = cinema;
            

            String bookingNo = "B-" + System.currentTimeMillis();

            window.foodMenuPanel.resetFood();

            JOptionPane.showMessageDialog(
                this,
                "Please select available seats!",
                "Success",
                JOptionPane.INFORMATION_MESSAGE
            );

            window.b4.setEnabled(true);
            window.setActive(window.b4);

            CardLayout cl = (CardLayout) window.contentPanel.getLayout();
            cl.show(window.contentPanel, "seats");
        });

    }

    private void showDialog(JTextField field, String messageText, String title) {
        JDialog dialog = new JDialog();
        dialog.setTitle(title);
        JLabel message = new JLabel(messageText);
        message.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        dialog.add(message);
        dialog.pack();
        dialog.setLocationRelativeTo(field);
        dialog.setModal(true);
        dialog.setVisible(true);
    }

    public void resetFields() {
        nameField.setText("");
        phoneField.setText("");
        timeBox.setSelectedItem(null);
        dateBox.setSelectedItem(null);
        cinemaBox.setSelectedItem(null);
        if (window.movieItem != null) window.movieItem.setQuantity(0);
    }
}

class FoodMenuPanel extends JPanel {

    RedWindow window;
    private JLabel finalTotalLabel;
    private BasketItem hotdogItem;
    private BasketItem popcodeItem;
    private JLabel hotdogQtyDisplay;
    private JLabel popcodeQtyDisplay;
    

    public FoodMenuPanel(RedWindow window) {
        this.window = window;

        setLayout(null);
        setBackground(Color.WHITE);
     
        // NEXT Button
        JButton nextButton = new JButton("NEXT");
        nextButton.setFont(new Font("Arial", Font.BOLD, 20));
        nextButton.setBackground(window.darkRed);
        nextButton.setForeground(Color.WHITE);
        nextButton.setFocusPainted(false);
        nextButton.setBorder(BorderFactory.createLineBorder(Color.BLACK, 3));
        nextButton.setBounds(650, 410, 130, 40);
        add(nextButton);

        // ----- LEFT SIDE - BASKET -----
        JPanel basketPanel = new JPanel();
        basketPanel.setLayout(null);
        basketPanel.setBackground(window.darkRed);
        basketPanel.setBounds(0, 0, 340, 450);
        basketPanel.setBorder(BorderFactory.createLineBorder(Color.BLACK, 3));

        // Basket title
        JLabel basketTitle = new JLabel("YOUR BASKET", SwingConstants.CENTER);
        basketTitle.setFont(new Font("Arial", Font.BOLD, 28));
        basketTitle.setForeground(Color.WHITE);
        basketTitle.setBounds(20, 20, 300, 40);
        basketPanel.add(basketTitle);

        // Column headers
        JLabel qtyHeader = new JLabel("Quantity", SwingConstants.CENTER);
        qtyHeader.setFont(new Font("Arial", Font.BOLD, 16));
        qtyHeader.setForeground(Color.WHITE);
        qtyHeader.setBounds(160, 70, 80, 30);
        basketPanel.add(qtyHeader);

        JLabel totalHeader = new JLabel("Total", SwingConstants.CENTER);
        totalHeader.setFont(new Font("Arial", Font.BOLD, 16));
        totalHeader.setForeground(Color.WHITE);
        totalHeader.setBounds(240, 70, 80, 30);
        basketPanel.add(totalHeader);

        // ONLY create movieItem if it doesn't exist yet
        if (window.movieItem == null) {
            window.movieItem = new BasketItem(basketPanel, 30, 110, window.selectedMovieTitle, window.ticketPrice);
        } else {
            // Re-add existing labels to this panel
            basketPanel.add(window.movieItem.nameLabel);
            basketPanel.add(window.movieItem.qtyLabel);
            basketPanel.add(window.movieItem.totalLabel);
            
            // Update with current values
            window.movieItem.updateItemName(window.selectedMovieTitle);
            window.movieItem.unitPrice = window.ticketPrice;
            window.movieItem.setQuantity(window.selectedSeatsCount);
        }
        
        hotdogItem = new BasketItem(basketPanel, 30, 180, "a. Hotdog with Drink", 110);
        popcodeItem = new BasketItem(basketPanel, 30, 250, "b. Popcorn with Drink", 99);
        
        // Separators
        JSeparator sep1 = new JSeparator();
        sep1.setBounds(20, 165, 300, 2);
        sep1.setForeground(Color.WHITE);
        basketPanel.add(sep1);

        JSeparator sep2 = new JSeparator();
        sep2.setBounds(20, 235, 300, 2);
        sep2.setForeground(Color.WHITE);
        basketPanel.add(sep2);

        JSeparator sep3 = new JSeparator();
        sep3.setBounds(20, 305, 300, 2);
        sep3.setForeground(Color.WHITE);
        basketPanel.add(sep3);

        // Total Cost
        JLabel totalTextLabel = new JLabel("Total Price:");
        totalTextLabel.setFont(new Font("Arial", Font.BOLD, 24));
        totalTextLabel.setForeground(Color.WHITE);
        totalTextLabel.setBounds(30, 370, 150, 40);
        basketPanel.add(totalTextLabel);

        finalTotalLabel = new JLabel("0");
        finalTotalLabel.setFont(new Font("Arial", Font.BOLD, 28));
        finalTotalLabel.setForeground(Color.WHITE);
        finalTotalLabel.setBounds(180, 370, 150, 40);
        basketPanel.add(finalTotalLabel);
        
        

        add(basketPanel);

        // ----- RIGHT SIDE - FOOD SELECTION -----
        // Title Panel
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBounds(380, 20, 400, 50);
        titlePanel.setBackground(Color.WHITE);
        titlePanel.setBorder(BorderFactory.createLineBorder(window.darkRed, 4));
        JLabel concessionsTitle = new JLabel("SELECT CONCESSIONS", SwingConstants.CENTER);
        concessionsTitle.setFont(new Font("Arial", Font.BOLD, 24));
        concessionsTitle.setForeground(window.darkRed);
        titlePanel.add(concessionsTitle);
        add(titlePanel);

        // Arrays to hold references
        JLabel[] hotdogQtyDisplayRef = new JLabel[1];
        JButton[] hotdogPlusRef = new JButton[1];
        JButton[] hotdogMinusRef = new JButton[1];

        JLabel[] popcodeQtyDisplayRef = new JLabel[1];
        JButton[] popcodePlusRef = new JButton[1];
        JButton[] popcodeMinusRef = new JButton[1];

        // Food Cards
     // Food Cards - now with image paths
        JPanel hotdogCard = createFoodCard("a. Hotdog with Drink", 110, window.darkRed,
                                           "src/hotdog.png",  // Add image path
                                           hotdogQtyDisplayRef, hotdogPlusRef, hotdogMinusRef);
        hotdogCard.setBounds(360, 90, 200, 300);
        add(hotdogCard);

        JPanel popcodeCard = createFoodCard("b. Popcorn with Drink", 99, window.darkRed,
                                            "src/popcorn.png",  // Add image path
                                            popcodeQtyDisplayRef, popcodePlusRef, popcodeMinusRef);
        popcodeCard.setBounds(580, 90, 200, 300);
        add(popcodeCard);

        // References
        hotdogQtyDisplay = hotdogQtyDisplayRef[0];
        JButton hotdogPlus = hotdogPlusRef[0];
        JButton hotdogMinus = hotdogMinusRef[0];

        popcodeQtyDisplay = popcodeQtyDisplayRef[0];
        JButton popcodePlus = popcodePlusRef[0];
        JButton popcodeMinus = popcodeMinusRef[0];

        // ----- Button Actions -----
        hotdogPlus.addActionListener(e -> {
            hotdogItem.setQuantity(hotdogItem.quantity + 1);
            hotdogQtyDisplay.setText(String.valueOf(hotdogItem.quantity));
            updateTotal();
        });

        hotdogMinus.addActionListener(e -> {
            if (hotdogItem.quantity > 0) {
                hotdogItem.setQuantity(hotdogItem.quantity - 1);
                hotdogQtyDisplay.setText(String.valueOf(hotdogItem.quantity));
                updateTotal();
            }
        });

        popcodePlus.addActionListener(e -> {
            popcodeItem.setQuantity(popcodeItem.quantity + 1);
            popcodeQtyDisplay.setText(String.valueOf(popcodeItem.quantity));
            updateTotal();
        });

        popcodeMinus.addActionListener(e -> {
            if (popcodeItem.quantity > 0) {
                popcodeItem.setQuantity(popcodeItem.quantity - 1);
                popcodeQtyDisplay.setText(String.valueOf(popcodeItem.quantity));
                updateTotal();
            }
        });
       nextButton.addActionListener(e -> {

    int finalTotal = window.movieItem.getTotal()
                   + hotdogItem.getTotal()
                   + popcodeItem.getTotal();

    // -----RECEIPT FRAME-----
    JFrame totalFrame = new JFrame("Booking Details");
    totalFrame.setSize(450, 600);
    totalFrame.setLayout(null);
    totalFrame.setLocationRelativeTo(null);
    totalFrame.getContentPane().setBackground(new Color(128, 0, 0));

    JPanel receiptPanel = new JPanel(null);
    receiptPanel.setBounds(50, 30, 330, 520);
    receiptPanel.setBackground(Color.WHITE);
    receiptPanel.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
    totalFrame.add(receiptPanel);

    // ----- TITLE -----
    JLabel title = new JLabel("BOOKING DETAILS", SwingConstants.CENTER);
    title.setBounds(20, 15, 290, 30);
    title.setFont(new Font("Arial", Font.BOLD, 20));
    receiptPanel.add(title);

    JLabel cinemaTitle = new JLabel("KAHIT SAAN CINEMA", SwingConstants.CENTER);
    cinemaTitle.setBounds(20, 45, 290, 18);
    cinemaTitle.setFont(new Font("Arial", Font.PLAIN, 12));
    receiptPanel.add(cinemaTitle);

    JLabel lineTop = new JLabel("---------------------------------------------------------------------");
    lineTop.setBounds(20, 65, 290, 15);
    receiptPanel.add(lineTop);

    int y = 90;

    //DETAILS
    JLabel customerName = new JLabel("Name: " + window.customerName);
    JLabel customerPhone = new JLabel("Phone: " + window.customerContact);
    JLabel movie  = new JLabel("Movie: " + window.selectedMovieTitle);
    JLabel date   = new JLabel("Date: " + window.bookedDate);
    JLabel time   = new JLabel("Showtime: " + window.bookedTime);
    JLabel cinema = new JLabel("Cinema: " + window.bookedCinema);
    String seatCodes = window.seatsPanel.getSelectedSeatCodes();
    JLabel seats = new JLabel("Seats: " + seatCodes);


    JLabel[] details = { customerName, customerPhone,movie, date, time, cinema, seats };

    for (JLabel d : details) {
        d.setBounds(20, y, 290, 22);
        d.setFont(new Font("Arial", Font.PLAIN, 14));
        receiptPanel.add(d);
        y += 28;
    }

    //FOOD ITEMS
    if (window.foodMenuPanel.hotdogItem.quantity > 0) {
        JLabel hotdogLabel = new JLabel(
            "Hotdog with Drink: " + window.foodMenuPanel.hotdogItem.quantity
        );
        hotdogLabel.setBounds(20, y, 290, 22);
        hotdogLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        receiptPanel.add(hotdogLabel);
        y += 25;
    }

    if (window.foodMenuPanel.popcodeItem.quantity > 0) {
        JLabel popcornLabel = new JLabel(
            "Popcorn with Drink: " + window.foodMenuPanel.popcodeItem.quantity
        );
        popcornLabel.setBounds(20, y, 290, 22);
        popcornLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        receiptPanel.add(popcornLabel);
        y += 28;
    }

   
    JLabel lineMid = new JLabel("---------------------------------------------------------------------");
    lineMid.setBounds(20, y, 290, 15);
    receiptPanel.add(lineMid);
    y += 16;

    // TOTAL
    JLabel total = new JLabel("Total: " + finalTotal + " pesos");
    total.setBounds(20, y, 290, 22);
    total.setFont(new Font("Arial", Font.BOLD, 14));
    receiptPanel.add(total);
    y += 22;

    
    JLabel lineBottom = new JLabel("---------------------------------------------------------------------");
    lineBottom.setBounds(20, y, 290, 12);
    receiptPanel.add(lineBottom);
    y += 16;

 // FOOTER LINE 1
    JLabel footer1 = new JLabel(
     "Please screenshot this receipt for reference",
     SwingConstants.CENTER
    );
    footer1.setBounds(20, y, 290, 14);
    footer1.setFont(new Font("Arial", Font.ITALIC, 11));
    receiptPanel.add(footer1);
    y += 14;

    // FOOTER LINE 2
    JLabel footer2 = new JLabel(
     "and present it to the cashier for payment.",
     SwingConstants.CENTER
    );
    footer2.setBounds(20, y, 290, 14);
    footer2.setFont(new Font("Arial", Font.ITALIC, 11));
    receiptPanel.add(footer2);
    y += 14;
    
    //QR TEXT
    JLabel qrText = new JLabel("\"Scan this and message us for verification\"", SwingConstants.CENTER);
    qrText.setBounds(20, y, 290, 12);
    qrText.setFont(new Font("Arial", Font.PLAIN, 10));
    receiptPanel.add(qrText);
    y+=10;
    
    //QR CODE IMAGE 
    ImageIcon qrIcon = new ImageIcon("src/qrcode.jpg");
    
    Image qrImg = qrIcon.getImage().getScaledInstance(95, 95, Image.SCALE_SMOOTH);
    qrIcon = new ImageIcon(qrImg);

    JLabel qrLabel = new JLabel(qrIcon);
    qrLabel.setBounds(118, y, 95, 95); 
    receiptPanel.add(qrLabel);
    
    y+= 100;
    
     //EXIT BUTTON
    JButton exitButton = new JButton("RETRY");
    exitButton.setFont(new Font("Arial", Font.BOLD, 11));
    exitButton.setBackground(Color.RED);
    exitButton.setForeground(Color.WHITE);
    exitButton.setFocusPainted(false);
    exitButton.setBounds(330, 507, 85, 35); 
    totalFrame.add(exitButton);

    exitButton.addActionListener(new ActionListener() {
        public void actionPerformed(ActionEvent e) {
            int confirm = JOptionPane.showConfirmDialog(
                totalFrame,
                "Do you want to book again?",
                "Confirmation",
                JOptionPane.YES_NO_OPTION
            );
            
            if (confirm == JOptionPane.YES_OPTION || confirm == JOptionPane.NO_OPTION) {
                // 1. Get the seat string (e.g., "A1, A2")
                String selectedSeatsStr = window.seatsPanel.getSelectedSeatCodes();
                
                // 2. Convert string to a Set<String> for the Manager
                Set<String> seatsToBook = new HashSet<>();
                if (!selectedSeatsStr.equals("None")) {
                    String[] splitSeats = selectedSeatsStr.split(", ");
                    for (String s : splitSeats) {
                        seatsToBook.add(s.trim());
                    }
                }

                SeatBookingManager.bookSeats(
                    window.selectedMovieTitle,
                    window.bookedDate,
                    window.bookedTime,
                    window.bookedCinema,
                    seatsToBook
                );
               

                System.out.println("=== SAVING TO DATABASE ===");
        
                
                 DatabaseManager.saveBooking(
                    "B-" + System.currentTimeMillis(),
                    window.customerName,        
                    window.customerContact,
                    window.selectedMovieTitle,
                    window.bookedDate,
                    window.bookedTime,
                    window.bookedCinema,
                    selectedSeatsStr, 
                    window.foodMenuPanel.getFoodSummary(),
                    finalTotal
                );
                 
                 window.adminPanel.addBooking(
                         "B-" + System.currentTimeMillis(),
                         window.customerName,
                         window.customerContact,
                         window.bookedDate,
                         window.bookedTime,
                         window.bookedCinema,
                         "Booked",
                         window.selectedMovieTitle,
                         window.seatsPanel.getSelectedSeatCodes(), 
                         window.foodMenuPanel.getFoodSummary()     
                     );
                
                // Clear the selection for the next user
                window.seatsPanel.clearSelectedSeats(); 
                window.foodMenuPanel.resetFood(); 
                window.bookPanel.resetFields();

                // Navigation Logic
                CardLayout cl = (CardLayout) window.contentPanel.getLayout();
                cl.show(window.contentPanel, "movies"); 
                
                window.setActive(window.b2);
                window.show("movies", window.b2);
                window.b3.setEnabled(false);
                window.b4.setEnabled(false);
                window.foodMenuPanel.resetFood() ;
                
                totalFrame.dispose();
            }
            
            if (confirm == JOptionPane.NO_OPTION) {
                System.exit(0); 
            }
        }
    });
    totalFrame.setVisible(true);
});

    }
    
    public String getFoodSummary() {
        StringBuilder sb = new StringBuilder();

        if (hotdogItem.quantity > 0) {
            sb.append("Hotdog x").append(hotdogItem.quantity).append(" ");
        }
        if (popcodeItem.quantity > 0) {
            sb.append("Popcorn x").append(popcodeItem.quantity).append(" ");
        }

        return sb.length() == 0 ? "None" : sb.toString().trim();
    }


	// Helper method to update total - now it's a class method!
    private void updateTotal() {
        int total = window.movieItem.getTotal() + hotdogItem.getTotal() + popcodeItem.getTotal();
        finalTotalLabel.setText(String.valueOf(total));
    }
    
    // Public method to refresh the basket from outside
    public void refreshBasket() {
        // Update movie item with current values
        if (window.movieItem != null) {
            window.movieItem.updateItemName(window.selectedMovieTitle);
            window.movieItem.unitPrice = window.ticketPrice;
            window.movieItem.setQuantity(window.selectedSeatsCount);
            updateTotal(); // Update the total label
        }
    }
    
    // Helper to create food cards safely
    private JPanel createFoodCard(String name, int price, Color darkRed, String imagePath,
            JLabel[] qtyDisplayOut, JButton[] plusOut, JButton[] minusOut) {
			JPanel card = new JPanel(null);
			card.setBackground(Color.WHITE);
			card.setBorder(BorderFactory.createLineBorder(Color.BLACK, 3));
			
			// Load and scale the image
			JLabel img = new JLabel();
			img.setBounds(30, 20, 140, 120);
			img.setBorder(BorderFactory.createLineBorder(Color.GRAY, 2));
			
			try {
			ImageIcon icon = new ImageIcon(imagePath);
			Image scaledImage = icon.getImage().getScaledInstance(140, 90, Image.SCALE_SMOOTH);
			img.setIcon(new ImageIcon(scaledImage));
			} catch (Exception e) {
			// If image fails to load, show gray background as fallback
			img.setBackground(Color.LIGHT_GRAY);
			img.setOpaque(true);
			System.out.println("Could not load image: " + imagePath);
			}
			
			card.add(img);
			
			JLabel nameLabel = new JLabel("<html><center>" + name + "</center></html>");
			nameLabel.setFont(new Font("Arial", Font.BOLD, 11));
			nameLabel.setBounds(10, 150, 180, 35);
			nameLabel.setHorizontalAlignment(SwingConstants.CENTER);
			card.add(nameLabel);
			
			JLabel priceLabel = new JLabel(String.valueOf(price), SwingConstants.CENTER);
			priceLabel.setFont(new Font("Arial", Font.BOLD, 24));
			priceLabel.setForeground(darkRed);
			priceLabel.setBounds(40, 190, 120, 40);
			card.add(priceLabel);
			
			JButton minus = new JButton("−");
			minus.setFont(new Font("Arial", Font.BOLD, 20));
			minus.setBackground(Color.GRAY);
			minus.setFocusPainted(false);
			minus.setBounds(20, 245, 50, 40);
			card.add(minus);
			
			JLabel qtyDisplay = new JLabel("0", SwingConstants.CENTER);
			qtyDisplay.setFont(new Font("Arial", Font.BOLD, 24));
			qtyDisplay.setForeground(Color.WHITE);
			qtyDisplay.setBackground(darkRed);
			qtyDisplay.setOpaque(true);
			qtyDisplay.setBounds(70, 245, 60, 40);
			card.add(qtyDisplay);
			
			JButton plus = new JButton("+");
			plus.setFont(new Font("Arial", Font.BOLD, 20));
			plus.setBackground(Color.GRAY);
			plus.setFocusPainted(false);
			plus.setBounds(130, 245, 50, 40);
			card.add(plus);
			
			// Output references
			qtyDisplayOut[0] = qtyDisplay;
			plusOut[0] = plus;
			minusOut[0] = minus;
			
			return card;
			}
    
    public void resetFood() {
        hotdogItem.setQuantity(0);
        popcodeItem.setQuantity(0);
        
     //taga reset the numbers on the right:
        if (hotdogQtyDisplay != null) {
            hotdogQtyDisplay.setText("0");
        }
        if (popcodeQtyDisplay != null) {
            popcodeQtyDisplay.setText("0");
        }
        updateTotal();
    }

	}


class HomePanel extends JPanel {

    private RedWindow window;
    private JLabel slideshow;
    private int slideIndex = 0;

    private String[] slideshowImages = {
        "src/nysm.png",
        "src/runningman.png",
        "src/meetgreet.png"
    };

    public HomePanel(RedWindow window) {
        this.window = window;

        setLayout(null);
        setBackground(window.darkRed);
        setBounds(0, 0, 800, 450);

        // LEFT IMAGE
        ImageIcon leftImg = new ImageIcon("src/Description.png");
        Image leftScaled = leftImg.getImage().getScaledInstance(210, 390, Image.SCALE_SMOOTH);

        JLabel leftPicture = new JLabel(new ImageIcon(leftScaled));
        leftPicture.setBounds(0, 10, 210, 380);
        add(leftPicture);

        // SLIDESHOW
        slideshow = new JLabel();
        slideshow.setBounds(570, 40, 200, 300);
        slideshow.setBorder(BorderFactory.createLineBorder(Color.WHITE, 4));
        setSlideImage(0);
        add(slideshow);

        // TIMER (auto rotate)
        new Timer(4000, e -> {
            slideIndex = (slideIndex + 1) % slideshowImages.length;
            setSlideImage(slideIndex);
        }).start();

        // ONLINE TICKETING BUTTON
        JButton otb = new JButton(
            "<html><center>CLICK ME<br>ONLINE CINEMA TICKETING</center></html>"
        );
        otb.setFont(new Font("Arial", Font.BOLD, 16));
        otb.setBorder(BorderFactory.createLineBorder(Color.ORANGE, 3));
        otb.setBackground(Color.WHITE);
        otb.setForeground(window.darkRed);
        otb.setMargin(new Insets(20, 40, 20, 40));
        otb.setBounds(250, 150, 300, 100);

        otb.addActionListener(e -> {
        	window.b2.setEnabled(true) ;
            window.setActive(window.b2);
            window.show("movies", window.b2);
        });

        add(otb);
    }

    private void setSlideImage(int index) {
        ImageIcon img = new ImageIcon(slideshowImages[index]);
        Image scaled = img.getImage().getScaledInstance(200, 300, Image.SCALE_SMOOTH);
        slideshow.setIcon(new ImageIcon(scaled));
    }
}

class MovieDetailsPanel extends JFrame {

    private RedWindow MainWindow;
    private String movieTitle;
    private String rating;
    private String genre;
    private String director;
    private String cast;
    private String description;
    private String availability;

        public MovieDetailsPanel(RedWindow mainWindow, String imagePath, ImageIcon posterImage) {
            setLayout(new BorderLayout());
            setBackground(mainWindow.darkRed);

        setTitle("Movie Details");
        setSize(800, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        getContentPane().setBackground(mainWindow.darkRed);
        setLayout(new BorderLayout());

        setMovieDetails(imagePath);

        // LEFT SIDE: Movie Poster
        JLabel movieImageLabel = new JLabel(posterImage);
        movieImageLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(movieImageLabel, BorderLayout.WEST);

        // RIGHT SIDE: Details Panel
        JPanel detailsPanel = new JPanel(null);
        detailsPanel.setBackground(mainWindow.darkRed);
        detailsPanel.setPreferredSize(new Dimension(500, 500));

        // Movie Title
        JLabel t = new JLabel(movieTitle, SwingConstants.CENTER);
        t.setForeground(Color.WHITE);
        t.setFont(new Font("Arial", Font.BOLD, 24));
        t.setBounds(100, 20, 350, 40);
        t.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.WHITE, 3),
                BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));
        detailsPanel.add(t);

        // Movie Info Labels
        JLabel r = new JLabel("Ratings: " + rating);
        r.setForeground(Color.WHITE);
        r.setFont(new Font("Arial", Font.PLAIN, 16));
        r.setBounds(10, 80, 400, 30);
        detailsPanel.add(r);

        JLabel g = new JLabel("Genre: " + genre);
        g.setForeground(Color.WHITE);
        g.setFont(new Font("Arial", Font.PLAIN, 16));
        g.setBounds(10, 110, 400, 30);
        detailsPanel.add(g);

        JLabel d = new JLabel("Director: " + director);
        d.setForeground(Color.WHITE);
        d.setFont(new Font("Arial", Font.PLAIN, 16));
        d.setBounds(10, 140, 400, 30);
        detailsPanel.add(d);

        JLabel c = new JLabel("Cast: " + cast);
        c.setForeground(Color.WHITE);
        c.setFont(new Font("Arial", Font.PLAIN, 16));
        c.setBounds(10, 170, 400, 30);
        detailsPanel.add(c);

        JLabel desc = new JLabel("<html>Description:<br>" + description + "</html>");
        desc.setForeground(Color.WHITE);
        desc.setFont(new Font("Arial", Font.PLAIN, 16));
        desc.setBounds(10, 200, 400, 80);
        detailsPanel.add(desc);

        JLabel av = new JLabel("Available in: " + availability);
        av.setForeground(Color.WHITE);
        av.setFont(new Font("Arial", Font.PLAIN, 16));
        av.setBounds(10, 290, 400, 30);
        detailsPanel.add(av);

        // BOOK APPOINTMENT BUTTON
        JButton bookButton = new JButton("Book Appointment");
        bookButton.setFont(new Font("Arial", Font.BOLD, 16));
        bookButton.setForeground(Color.WHITE);
        bookButton.setBackground(Color.ORANGE);
        bookButton.setFocusPainted(false);
        bookButton.setBorder(BorderFactory.createLineBorder(Color.WHITE, 4));
        bookButton.setOpaque(true);
        bookButton.setBounds(140, 400, 220, 40);
        bookButton.addActionListener(e -> {
            // Save selected movie title globally
            mainWindow.selectedMovieTitle = movieTitle;

            // Enable booking tab
            mainWindow.b3.setEnabled(true);
            mainWindow.setActive(mainWindow.b3);

            // Go to booking panel
            CardLayout cl = (CardLayout) mainWindow.contentPanel.getLayout();
            cl.show(mainWindow.contentPanel, "book");

            dispose(); // close details window
        });

        
        
        detailsPanel.add(bookButton);

        add(detailsPanel, BorderLayout.CENTER);
        setVisible(true);
    }

    // Determine movie details based on imagePath
    private void setMovieDetails(String imagePath) {
        if (imagePath.contains("meetgreet")) {
            movieTitle = "Meet, Greet & Bye";
            rating = "7.4";
            genre = "Family Drama";
            director = "Cathy Garcia-Sampana";
            cast = "Maricel Soriano, Piolo Pascual, Joshua Garcia, Belle Mariano, Juan Karlos Labajo";
            description = "The Facundo family's lives are upended when they discover their mother's cancer has returned. The four children work together to make her final wish come true.";
            availability = "2D";

        } else if (imagePath.contains("nysm")) {
            movieTitle = "Now You See Me: Now You Don't";
            rating = "6.2";
            genre = "Thriller / Crime";
            director = "Ruben Fleischer";
            cast = "Jesse Eisenberg, Woody Harrelson, Dave Franco";
            description = "A diamond heist reunites retired Horsemen illusionists with new performers Greenblatt, Smith and Sessa as they target dangerous criminals.";
            availability = "2D";

        } else if (imagePath.contains("runningman")) {
            movieTitle = "Running Man";
            rating = "6.7";
            genre = "Action / Adventure";
            director = "Edgar Wright";
            cast = "Glen Powell, Alyssa Benn, Sienna Benn";
            description = "A man joins a game show in which contestants, allowed to flee anywhere in the world, are pursued by 'hunters' hired to kill them.";
            availability = "2D";
        }
    }
}

class MoviesPanel extends JPanel {

    private RedWindow window;

    public MoviesPanel(RedWindow window) {
        this.window = window;

        setLayout(null);
        setBackground(window.darkRed);

        // NOW SHOWING title panel
        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BorderLayout());
        titlePanel.setBounds(200, 10, 400, 40);
        titlePanel.setBackground(Color.WHITE);
        titlePanel.setBorder(BorderFactory.createLineBorder(Color.ORANGE, 4));

        JLabel nowShowing = new JLabel("NOW SHOWING", SwingConstants.CENTER);
        nowShowing.setFont(new Font("Arial", Font.BOLD, 24));
        nowShowing.setForeground(window.darkRed);
        titlePanel.add(nowShowing);
        add(titlePanel);

        // CLICK POSTER label
        JLabel click = new JLabel("CLICK POSTER TO BUY TICKETS", SwingConstants.CENTER);
        click.setFont(new Font("Arial", Font.BOLD, 14));
        click.setForeground(Color.WHITE);
        click.setBounds(200, 50, 400, 30);
        add(click);

        // Posters
        add(window.MoviePosters("src/meetgreet.png", 50, 95));
        add(window.MoviePosters("src/nysm.png", 300, 95));
        add(window.MoviePosters("src/runningman.png", 550, 95));


        // Poster numbers
        JLabel num1 = new JLabel("1");
        num1.setFont(new Font("Arial", Font.BOLD, 80));
        num1.setForeground(Color.BLACK);
        num1.setBounds(15, 170, 100, 100);
        add(num1);

        JLabel num2 = new JLabel("2");
        num2.setFont(new Font("Arial", Font.BOLD, 80));
        num2.setForeground(Color.BLACK);
        num2.setBounds(260, 170, 100, 100);
        add(num2);

        JLabel num3 = new JLabel("3");
        num3.setFont(new Font("Arial", Font.BOLD, 80));
        num3.setForeground(Color.BLACK);
        num3.setBounds(510, 170, 100, 100);
        add(num3);
    }
}

class SelectsSeatsPanel extends JPanel {

    RedWindow window;
    
    private ArrayList<String> selectedSeats = new ArrayList<>();
    JLabel totalLabel;
    JButton[][] seats = new JButton[6][12];

    // Colors for seat status
    private final Color available = Color.BLACK;
    private final Color selected = Color.YELLOW;
    private final Color sold = Color.GRAY;

    public SelectsSeatsPanel(RedWindow window) {
        this.window = window;

        setLayout(null);
        setBackground(window.darkRed);
        
        this.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                loadBookedSeats();
            }
        });

        // -----Total Label-----
        totalLabel = new JLabel("TOTAL: 0 pesos");
        totalLabel.setFont(new Font("Arial", Font.BOLD, 22));
        totalLabel.setForeground(Color.WHITE);
        totalLabel.setBounds(20, 15, 300, 30);
        add(totalLabel);

        //-----Legend Panel-----
        JPanel legendPanel = new JPanel();
        legendPanel.setLayout(null);
        legendPanel.setBounds(200, 10, 400, 40);
        legendPanel.setBackground(window.darkRed);
        add(legendPanel);

        // Legend items
        addLegendItem(legendPanel, Color.YELLOW, "Your Seat", 35);
        addLegendItem(legendPanel, Color.BLACK, "Available", 160);
        addLegendItem(legendPanel, Color.GRAY, "Sold", 295);

        // ------Screen Panel------
        JPanel screenPanel = new JPanel(new BorderLayout());
        screenPanel.setBounds(200, 60, 400, 50);
        screenPanel.setBackground(Color.WHITE);
        screenPanel.setBorder(BorderFactory.createLineBorder(Color.ORANGE, 4));

        JLabel screenLabel = new JLabel("SCREEN", SwingConstants.CENTER);
        screenLabel.setFont(new Font("Arial", Font.BOLD, 24));
        screenLabel.setForeground(window.darkRed);
        screenPanel.add(screenLabel);

        add(screenPanel);

        // -----Seat Grid-----
        createSeatGrid();

        // -----Proceed Button-----
        JButton doneButton = new JButton("PROCEED");
        doneButton.setFont(new Font("Arial", Font.BOLD, 14));
        doneButton.setBackground(Color.ORANGE);
        doneButton.setForeground(Color.WHITE);
        doneButton.setFocusPainted(false);
        doneButton.setBorder(BorderFactory.createLineBorder(Color.WHITE, 3));
        doneButton.setBounds(650, 15, 120, 40);
        doneButton.addActionListener(e -> proceedToFood());
        add(doneButton);
    }

    private void createSeatGrid() {
        int startX = 120, startY = 120;
        int seatSize = 44, gap = 5;
        char[] rowLetters = {'A', 'B', 'C', 'D', 'E', 'F'};
        int rows = rowLetters.length;
        int cols = 12;

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                JButton seat = new JButton(String.valueOf(c + 1));
                seat.setFont(new Font("Arial", Font.BOLD, 11));
                seat.setBounds(startX + c * (seatSize + gap), startY + r * (seatSize + gap), seatSize, seatSize);
                seat.setBackground(available);
                seat.setForeground(Color.WHITE);
                seat.setFocusPainted(false);
                seat.setBorder(BorderFactory.createLineBorder(Color.WHITE, 1));

                final JButton btn = seat;
                btn.addActionListener(e -> toggleSeat(btn));

                seats[r][c] = seat;
                add(seat);
            }

            // Left row label
            JLabel leftLabel = new JLabel("" + rowLetters[r], SwingConstants.CENTER);
            leftLabel.setFont(new Font("Arial", Font.BOLD, 14));
            leftLabel.setForeground(Color.WHITE);
            leftLabel.setBounds(startX - 30, startY + r * (seatSize + gap) + seatSize / 4, 20, 20);
            add(leftLabel);

            // Right row label
            JLabel rightLabel = new JLabel("" + rowLetters[r], SwingConstants.CENTER);
            rightLabel.setFont(new Font("Arial", Font.BOLD, 14));
            rightLabel.setForeground(Color.WHITE);
            rightLabel.setBounds(startX + (cols * (seatSize + gap)) + 10, startY + r * (seatSize + gap) + seatSize / 4, 20, 20);
            add(rightLabel);
        }
    }

    //LOAD SEATS SPECIFIC TO MOVIE + DATE + TIME + CINEMA
    public void loadBookedSeats() {
        // Clear current user selection first
        selectedSeats.clear();
        window.selectedSeatsCount = 0;
        
        // Retrieve "Sold" seats for this specific Movie/Date/Time/Cinema combo
        Set<String> bookedSeatsSet = SeatBookingManager.getBookedSeats(
            window.selectedMovieTitle,
            window.bookedDate,
            window.bookedTime,
            window.bookedCinema
        );

        System.out.println("Refreshing Seats for: " + window.selectedMovieTitle + " | " + window.bookedDate + " | " + window.bookedTime);

        // Reset all seats visually
        for (int r = 0; r < seats.length; r++) {
            for (int c = 0; c < seats[r].length; c++) {
                String seatCode = getSeatCodeByPosition(r, c);
                
                // If it's in the set, it's SOLD
                if (bookedSeatsSet.contains(seatCode)) {
                    seats[r][c].setBackground(sold);
                    seats[r][c].setEnabled(false); // Cannot click
                } 
                // Otherwise it is AVAILABLE
                else {
                    seats[r][c].setBackground(available);
                    seats[r][c].setEnabled(true);
                }
            }
        }
        
        updateTotal();
    }

    private void toggleSeat(JButton b) {
        if (b.getBackground() == sold) return; // double check protection

        String seatCode = getSeatCode(b);

        if (b.getBackground() == available) {
            b.setBackground(selected);
            selectedSeats.add(seatCode);
        } else {
            b.setBackground(available);
            selectedSeats.remove(seatCode);
        }

        updateTotal();
    }

    private String getSeatCode(JButton seat) {
        int row = -1, col = -1;

        for (int r = 0; r < seats.length; r++) {
            for (int c = 0; c < seats[r].length; c++) {
                if (seats[r][c] == seat) {
                    row = r;
                    col = c;
                }
            }
        }

        return getSeatCodeByPosition(row, col);
    }
    
    private String getSeatCodeByPosition(int row, int col) {
        char rowLetter = (char) ('A' + row);
        return rowLetter + String.valueOf(col + 1);
    }
    private void load() {
    selectedSeats.clear();
    window.selectedSeatsCount = 0;

    Set<String> bookedSeatsSet = SeatBookingManager.getBookedSeats(
        window.selectedMovieTitle,
        window.bookedDate,
        window.bookedTime,
        window.bookedCinema
    );

    for (int r = 0; r < seats.length; r++) {
        for (int c = 0; c < seats[r].length; c++) {
            String seatCode = getSeatCodeByPosition(r, c);

            if (bookedSeatsSet.contains(seatCode)) {
                seats[r][c].setBackground(sold);
                seats[r][c].setEnabled(false);
            } else {
                seats[r][c].setBackground(available);
                seats[r][c].setEnabled(true);
            }
        }
    }

    updateTotal();
}


    private void updateTotal() {
        // If user somehow got here without picking a cinema, boot them back
        if (window.ticketPrice == 0) {
            // Logic to handle error or return to previous screen
            totalLabel.setText("TOTAL: 0 pesos");
            return;
        }

        int selectedCount = selectedSeats.size();
        window.selectedSeatsCount = selectedCount;
        
        // Update the basket item immediately for visual feedback
        if (window.movieItem != null) {
            window.movieItem.setQuantity(selectedCount);
        }
        
        int totalPrice = selectedCount * window.ticketPrice;
        totalLabel.setText("TOTAL: " + totalPrice + " pesos");
    }

    private void proceedToFood() {
        if (window.selectedSeatsCount == 0) {
            JOptionPane.showMessageDialog(
                this,
                "Please select at least one seat!",
                "No Seats Selected",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }
        
        
        for (JButton[] row : seats) {
            for (JButton seat : row) {
                if (seat.getBackground() == selected) {
                    seat.setBackground(sold);
                    seat.setEnabled(false);
                }
            }
        }

        JOptionPane.showMessageDialog(
            null,
            "Proceed to the Menu",
            "Success",
            JOptionPane.INFORMATION_MESSAGE
        );
        
        CardLayout cl = (CardLayout) window.contentPanel.getLayout();
        cl.show(window.contentPanel, "food");
        
        // Ensure food panel is synced
        window.foodMenuPanel.refreshBasket();
    }

    private void addLegendItem(JPanel panel, Color color, String text, int x) {
        JPanel square = new JPanel();
        square.setBackground(color);
        square.setBounds(x, 10, 20, 20);
        panel.add(square);

        JLabel label = new JLabel(text);
        label.setForeground(Color.WHITE);
        label.setBounds(x + 25, 10, 100, 20);
        panel.add(label);
    }
    
    public String getSelectedSeatCodes() {
        if (selectedSeats.isEmpty()) return "None";
        return String.join(", ", selectedSeats);
    }
    
    public void clearSelectedSeats() {
        selectedSeats.clear();
    }
}




class LoginPanel extends JFrame {
    Color darkRed = new Color(128, 0, 0);
    private RedWindow window;
    
    public LoginPanel(RedWindow window) {
        this.window = window;
        initializeLogin();
    }
    
    private void initializeLogin() {
        setTitle("Admin Login");
        setSize(500, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        getContentPane().setBackground(darkRed);
        setLayout(null);
        
        JLabel label = new JLabel("Online Cinema Ticket Admin", SwingConstants.CENTER);
        label.setFont(new Font("Arial", Font.BOLD, 25));
        label.setForeground(darkRed);
        label.setBackground(Color.WHITE);
        label.setOpaque(true);
        label.setBounds(60, 15, 370, 50);
        label.setBorder(BorderFactory.createLineBorder(Color.ORANGE, 4));
        add(label);
        
        JLabel id = new JLabel("Admin ID: ");
        id.setFont(new Font("Arial", Font.BOLD, 25));
        id.setForeground(Color.WHITE);
        id.setBounds(40, 90, 230, 25);
        add(id);
        
        JLabel pass = new JLabel("Password: ");
        pass.setFont(new Font("Arial", Font.BOLD, 25));
        pass.setForeground(Color.WHITE);
        pass.setBounds(40, 140, 230, 25);
        add(pass);
        
        JTextField nameinput = new JTextField();
        nameinput.setBounds(175, 90, 250, 25);
        add(nameinput);
        
        JPasswordField passinput = new JPasswordField();
        passinput.setBounds(175, 140, 250, 25);
        passinput.setEchoChar('*');
        add(passinput);
        
        JButton logb = new JButton("LOGIN");
        logb.setFont(new Font("Arial", Font.BOLD, 25));
        logb.setBounds(190, 190, 130, 30);
        logb.setFocusable(false);
        add(logb);
        
        logb.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                try {
                    int adminId = Integer.parseInt(nameinput.getText());
                    String password = new String(passinput.getPassword());
                    
                    if (adminId == 12345 && password.equals("Admin1")) {
                        // Show the admin panel that's already created
                        window.adminPanel.setVisible(true);
                        dispose();
                    } else {
                        JOptionPane.showMessageDialog(
                            LoginPanel.this,
                            "Admin ID or Password is Incorrect. Try Again!",
                            "Login Failed",
                            JOptionPane.ERROR_MESSAGE
                        );
                        nameinput.setText("");
                        passinput.setText("");
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(
                        LoginPanel.this,
                        "Admin ID must be a number!",
                        "Invalid Input",
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        });
        
        setVisible(true);
    }
}
class AdminPanel extends JFrame {
    
    private JTable adminTable;
    private DefaultTableModel tableModel;
    private Color darkRed = new Color(139, 0, 0);
    
    
    public AdminPanel() {
    	initializeFrame();
        createTable();
        createUI();
}

	private void initializeFrame() {
        setTitle("Admin");
        setSize(1000, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        getContentPane().setBackground(Color.WHITE);
    }
    
    private void createTable() {
        // headers
        String[] columnNames = {"No.", "Name", "Contact No.", "Date", "Time", "Location", "Booking Status", "Movie Name", "Seats", "Food", ""};
        tableModel = new DefaultTableModel(columnNames, 0);
        adminTable = new JTable(tableModel);
        
        // empty strings ("")
        for (int i = 0; i < 5; i++) {
            tableModel.addRow(new Object[]{"", "", "", "", "", "", "", "", "", "", "Cancel"});
        }
        
        adminTable.setRowHeight(30);
        adminTable.setDefaultEditor(Object.class, null);
        adminTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        adminTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
     // Fix delete column width
        adminTable.getColumnModel().getColumn(10).setPreferredWidth(80);
        adminTable.getColumnModel().getColumn(10).setMaxWidth(80);
        adminTable.getColumnModel().getColumn(10).setMinWidth(80);

        // Center delete text
        DefaultTableCellRenderer deleteRenderer = new DefaultTableCellRenderer();
        deleteRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        adminTable.getColumnModel().getColumn(10).setCellRenderer(deleteRenderer);
        
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < adminTable.getColumnCount(); i++) {
            adminTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
    }

   
    public void addBooking(String no, String name, String contact, String date, 
                           String time, String location, String status, 
                           String movie, String seats, String food) {
        
        if (tableModel.getRowCount() > 0 && tableModel.getValueAt(0, 1).equals("")) {
            tableModel.setRowCount(0);
        }
        
        // Variables in d row
        tableModel.addRow(new Object[]{no, name, contact, date, time, location, status, movie, seats, food, "Cancel"});
    }
    
    
    private void createUI() {
        // Header label
        JLabel headerLabel = new JLabel("ADMIN", SwingConstants.CENTER);
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        headerLabel.setForeground(darkRed);
        
        // Main panel
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.add(headerLabel, BorderLayout.NORTH);
        
        // Scroll pane for table
        JScrollPane scrollPane = new JScrollPane(adminTable);
        scrollPane.getViewport().setBackground(Color.WHITE);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        // Add to frame
        getContentPane().removeAll();
        add(mainPanel);
        revalidate();
        
        //Pang delet ng ano, laman ng row
        adminTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {

                int row = adminTable.rowAtPoint(e.getPoint());
                int col = adminTable.columnAtPoint(e.getPoint());

                if (col == adminTable.getColumnCount() - 1) {

                    DefaultTableModel model = (DefaultTableModel) adminTable.getModel();

                    model.setValueAt("", row, 0); 
                    model.setValueAt("", row, 1); 
                    model.setValueAt("", row, 2); 
                    model.setValueAt("", row, 3); 
                    model.setValueAt("", row, 4); 
                    model.setValueAt("", row, 5); 
                    model.setValueAt("", row, 6); 
                    model.setValueAt("", row, 7); 
                    model.setValueAt("", row, 8); 
                    model.setValueAt("", row, 9); 

                    model.setValueAt("Cancel", row, 10);
                }
            }
        });
        
    }
    
    
    // Getter for table model (if you need to access it externally)
    public DefaultTableModel getTableModel() {
        return tableModel;
    }
    
    
}

class BookingKey {
    private String movie;
    private String date;
    private String time;
    private String cinema;
    
    public BookingKey(String movie, String date, String time, String cinema) {
        this.movie = movie != null ? movie : "";
        this.date = date != null ? date : "";
        this.time = time != null ? time : "";
        this.cinema = cinema != null ? cinema : "";
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof BookingKey)) return false;
        BookingKey other = (BookingKey) obj;
        return movie.equals(other.movie) && 
               date.equals(other.date) && 
               time.equals(other.time) && 
               cinema.equals(other.cinema);
    }
    
    @Override
    public int hashCode() {
        return (movie + date + time + cinema).hashCode();
    }
    
    @Override
    public String toString() {
        return movie + " | " + date + " | " + time + " | " + cinema;
    }
}

// ------SEAT BOOKING MANAGER------
class SeatBookingManager {
    // Static storage: Key = (movie, date, time, cinema), Value = Set of booked seat codes
    private static HashMap<BookingKey, Set<String>> bookedSeats = new HashMap<>();
    
    //  Helper method to extract cinema name from full text
    private static String extractCinemaName(String cinemaText) {
        if (cinemaText == null) return "";
        // "Cinema 1 (250 pesos)" → "Cinema 1"
        if (cinemaText.contains("(")) {
            return cinemaText.substring(0, cinemaText.indexOf("(")).trim();
        }
        return cinemaText.trim();
    }
    
    // Book seats for a specific showing
    public static void bookSeats(String movie, String date, String time, String cinema, Set<String> seats) {
        String cleanCinema = extractCinemaName(cinema);
        BookingKey key = new BookingKey(movie, date, time, cleanCinema);
        
        if (!bookedSeats.containsKey(key)) {
            bookedSeats.put(key, new HashSet<>());
        }
        
        bookedSeats.get(key).addAll(seats);
        
        System.out.println("✅ Booked seats for: " + key);
        System.out.println("   Seats: " + seats);
    }
    
    // Get all booked seats for a specific showing
    public static Set<String> getBookedSeats(String movie, String date, String time, String cinema) {
        String cleanCinema = extractCinemaName(cinema);
        BookingKey key = new BookingKey(movie, date, time, cleanCinema);
        Set<String> result = bookedSeats.getOrDefault(key, new HashSet<>());
        
        System.out.println("🔍 Looking up seats for: " + key);
        System.out.println("   Found: " + result);
        
        return result;
    }
    
    // Check if a specific seat is booked
    public static boolean isSeatBooked(String movie, String date, String time, String cinema, String seatCode) {
        Set<String> booked = getBookedSeats(movie, date, time, cinema);
        return booked.contains(seatCode);
    }
    
    // Clear all bookings (for testing)
    public static void clearAllBookings() {
        bookedSeats.clear();
        System.out.println("🗑️ All seat bookings cleared");
    }
    
    // Pang Debug: Print all bookings
    public static void printAllBookings() {
        System.out.println("\n=== ALL SEAT BOOKINGS ===");
        for (BookingKey key : bookedSeats.keySet()) {
            System.out.println(key + " → " + bookedSeats.get(key));
        }
        System.out.println("========================\n");
    }
}




