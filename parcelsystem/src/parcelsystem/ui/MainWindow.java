package parcelsystem.ui;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author ANGILI PALACIOS
 */
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.TitledBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import parcelsystem.center.Center;
import parcelsystem.list.LinkedList;
import parcelsystem.worker.ClassifierThread;
import parcelsystem.worker.DispatchThread;
import parcelsystem.worker.DriverThread;
import parcelsystem.worker.PackerThread;
import parcelsystem.worker.ReceptionThread;
import parcelsystem.worker.StorageThread;

public class MainWindow extends JFrame {

    private static final Color BG = new Color(236, 242, 239);
    private static final Color FOREST = new Color(31, 77, 58);
    private static final Color TEAL = new Color(14, 116, 144);
    private static final Color CLAY = new Color(161, 92, 56);
    private static final Color GREEN = new Color(22, 128, 74);
    private static final Color AMBER = new Color(180, 110, 20);
    private static final Color RED = new Color(163, 59, 50);
    private static final Color INK = new Color(32, 36, 42);

    private Center center;
    private LinkedList<Thread> workers;
    private Timer timer;

    private JLabel statusLabel;
    private JLabel receptionInfo;
    private JLabel storageInfo;
    private JLabel classificationInfo;
    private JLabel packingInfo;
    private JLabel dispatchInfo;

    private JProgressBar receptionBar;
    private JProgressBar storageBar;
    private JProgressBar classificationBar;
    private JProgressBar packingBar;
    private JProgressBar dispatchBar;

    private JTextArea receptionArea;
    private JTextArea storageArea;
    private JTextArea classificationArea;
    private JTextArea packingArea;
    private JTextArea route1;
    private JTextArea route2;
    private JTextArea route3;
    private JTextArea route4;
    private JTextArea driversArea;
    private JTextArea deliveredArea;
    private JTextArea returnedArea;
    private JTextArea logArea;

    private JButton startButton;
    private JButton pauseButton;
    private JButton resumeButton;
    private JButton stopButton;
    private JButton restartButton;
    private JButton statsButton;

    public MainWindow() {
        center = new Center();
        workers = new LinkedList<Thread>();
        setTitle("Centro logístico");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        build();
        timer = new Timer(500, new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                refresh();
            }
        });
        timer.start();
        refresh();
        setSize(1180, 760);
        setLocationRelativeTo(null);
    }

    public static void open() {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                MainWindow window = new MainWindow();
                window.setVisible(true);
            }
        });
    }

    private void build() {
        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBackground(BG);
        root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        root.add(buildHeader(), BorderLayout.NORTH);

        receptionInfo = infoLabel(FOREST);
        storageInfo = infoLabel(TEAL);
        classificationInfo = infoLabel(FOREST);
        packingInfo = infoLabel(CLAY);
        dispatchInfo = infoLabel(FOREST);

        receptionBar = makeBar(FOREST);
        storageBar = makeBar(TEAL);
        classificationBar = makeBar(FOREST);
        packingBar = makeBar(CLAY);
        dispatchBar = makeBar(FOREST);

        receptionArea = makeArea(false);
        storageArea = makeArea(false);
        classificationArea = makeArea(false);
        packingArea = makeArea(false);
        route1 = makeArea(false);
        route2 = makeArea(false);
        route3 = makeArea(false);
        route4 = makeArea(false);
        driversArea = makeArea(false);
        deliveredArea = makeArea(false);
        returnedArea = makeArea(false);
        logArea = makeArea(true);

        JPanel row1 = new JPanel(new GridLayout(1, 3, 8, 8));
        row1.setOpaque(false);
        row1.add(makeZone("Recepción", FOREST, receptionInfo, receptionBar, receptionArea));
        row1.add(makeZone("Almacén", TEAL, storageInfo, storageBar, storageArea));
        row1.add(makeZone("Clasificación", FOREST, classificationInfo, classificationBar, classificationArea));

        JPanel routes = new JPanel(new GridLayout(1, 4, 6, 6));
        routes.setOpaque(false);
        routes.add(makeZone("Ruta 1", FOREST, new JLabel(" "), null, route1));
        routes.add(makeZone("Ruta 2", TEAL, new JLabel(" "), null, route2));
        routes.add(makeZone("Ruta 3", FOREST, new JLabel(" "), null, route3));
        routes.add(makeZone("Ruta 4", CLAY, new JLabel(" "), null, route4));

        JPanel dispatch = new JPanel(new BorderLayout(4, 6));
        dispatch.setBackground(Color.WHITE);
        dispatch.setBorder(colorBorder("Expedición", FOREST));
        JPanel dispatchTop = new JPanel(new BorderLayout(8, 0));
        dispatchTop.setOpaque(false);
        dispatchTop.setBorder(BorderFactory.createEmptyBorder(4, 8, 0, 8));
        dispatchTop.add(dispatchInfo, BorderLayout.WEST);
        dispatchTop.add(dispatchBar, BorderLayout.CENTER);
        dispatch.add(dispatchTop, BorderLayout.NORTH);
        routes.setBorder(BorderFactory.createEmptyBorder(0, 6, 6, 6));
        dispatch.add(routes, BorderLayout.CENTER);

        JPanel row2 = new JPanel(new GridLayout(1, 2, 8, 8));
        row2.setOpaque(false);
        row2.add(makeZone("Empaquetado", CLAY, packingInfo, packingBar, packingArea));
        row2.add(dispatch);

        JPanel row3 = new JPanel(new GridLayout(1, 4, 8, 8));
        row3.setOpaque(false);
        row3.add(makeZone("Repartidores", FOREST, new JLabel(" "), null, driversArea));
        row3.add(makeZone("Entregados", GREEN, new JLabel(" "), null, deliveredArea));
        row3.add(makeZone("Devueltos", RED, new JLabel(" "), null, returnedArea));
        row3.add(makeZone("Registro", INK, new JLabel(" "), null, logArea));

        JPanel board = new JPanel(new GridLayout(3, 1, 8, 8));
        board.setOpaque(false);
        board.add(row1);
        board.add(row2);
        board.add(row3);
        root.add(board, BorderLayout.CENTER);
        setContentPane(root);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(8, 8));
        header.setBackground(FOREST);
        header.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        JLabel title = new JLabel("Sistema de paquetería");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        statusLabel = new JLabel("En espera");
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        statusLabel.setForeground(Color.WHITE);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(title, BorderLayout.WEST);
        top.add(statusLabel, BorderLayout.EAST);

        startButton = makeButton("Iniciar", GREEN);
        pauseButton = makeButton("Pausar", AMBER);
        resumeButton = makeButton("Reanudar", TEAL);
        stopButton = makeButton("Detener", RED);
        restartButton = makeButton("Reiniciar", INK);
        statsButton = makeButton("Estadísticas", CLAY);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(startButton);
        buttons.add(pauseButton);
        buttons.add(resumeButton);
        buttons.add(stopButton);
        buttons.add(restartButton);
        buttons.add(statsButton);

        header.add(top, BorderLayout.NORTH);
        header.add(buttons, BorderLayout.SOUTH);

        startButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                startWorkers();
            }
        });
        pauseButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                center.pause();
                refresh();
            }
        });
        resumeButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                center.resume();
                refresh();
            }
        });
        stopButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                stopWorkers();
                refresh();
            }
        });
        restartButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                restartWorkers();
            }
        });
        statsButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                JOptionPane.showMessageDialog(MainWindow.this, center.getStats(), "Estadísticas", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        return header;
    }

    private JButton makeButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setUI(new BasicButtonUI());
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        button.setOpaque(true);
        return button;
    }

    private JLabel infoLabel(Color color) {
        JLabel label = new JLabel("0 / 0");
        label.setFont(new Font("SansSerif", Font.BOLD, 13));
        label.setForeground(color);
        return label;
    }

    private JTextArea makeArea(boolean dark) {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 13));
        area.setMargin(new java.awt.Insets(6, 8, 6, 8));
        if (dark) {
            area.setBackground(INK);
            area.setForeground(new Color(236, 236, 236));
            area.setCaretColor(Color.WHITE);
        } else {
            area.setBackground(new Color(250, 252, 250));
        }
        return area;
    }

    private JProgressBar makeBar(Color color) {
        JProgressBar bar = new JProgressBar();
        bar.setStringPainted(true);
        bar.setForeground(color);
        bar.setBackground(new Color(226, 232, 228));
        return bar;
    }

    private TitledBorder colorBorder(String title, Color color) {
        return BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(color, 2),
                title,
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 14),
                color);
    }

    private JPanel makeZone(String title, Color color, JLabel info, JProgressBar bar, JTextArea area) {
        JPanel panel = new JPanel(new BorderLayout(4, 4));
        panel.setBackground(Color.WHITE);
        panel.setBorder(colorBorder(title, color));
        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
        head.add(info, BorderLayout.NORTH);
        if (bar != null) {
            head.add(bar, BorderLayout.SOUTH);
        }
        panel.add(head, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private void styleButton(JButton button, boolean enabled, Color color) {
        button.setEnabled(enabled);
        if (enabled) {
            button.setBackground(color);
            button.setForeground(Color.WHITE);
        } else {
            button.setBackground(new Color(210, 214, 212));
            button.setForeground(new Color(120, 120, 120));
        }
    }

    private void startWorkers() {
        if (hasAlive() || center.isRunning()) {
            return;
        }
        center.start();
        workers.clear();
        workers.add(new ReceptionThread(center));
        workers.add(new StorageThread(center));
        workers.add(new DispatchThread(center));
        int i = 1;
        while (i <= 3) {
            workers.add(new ClassifierThread(center, i));
            i++;
        }
        i = 1;
        while (i <= 2) {
            workers.add(new PackerThread(center, i));
            i++;
        }
        i = 0;
        while (i < center.getDriverCount()) {
            workers.add(new DriverThread(center, center.getDriver(i)));
            i++;
        }
        i = 0;
        while (i < workers.size()) {
            workers.get(i).start();
            i++;
        }
        refresh();
    }

    private void stopWorkers() {
        center.stop();
        interruptWorkers();
    }

    private void restartWorkers() {
        center.stop();
        interruptWorkers();
        Timer wait = new Timer(300, null);
        wait.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (!hasAlive()) {
                    wait.stop();
                    center.restart();
                    startWorkers();
                }
            }
        });
        wait.start();
    }

    private void interruptWorkers() {
        int i = 0;
        while (i < workers.size()) {
            workers.get(i).interrupt();
            i++;
        }
    }

    private boolean hasAlive() {
        int i = 0;
        while (i < workers.size()) {
            if (workers.get(i).isAlive()) {
                return true;
            }
            i++;
        }
        return false;
    }

    private void refresh() {
        receptionArea.setText(center.getReceptionText());
        storageArea.setText(center.getStorageText());
        classificationArea.setText(center.getClassificationText());
        packingArea.setText(center.getPackingText());
        route1.setText(center.getRouteText("Ruta 1"));
        route2.setText(center.getRouteText("Ruta 2"));
        route3.setText(center.getRouteText("Ruta 3"));
        route4.setText(center.getRouteText("Ruta 4"));
        driversArea.setText(center.getDriversText());
        deliveredArea.setText(center.getDeliveredText());
        returnedArea.setText(center.getReturnedText());
        logArea.setText(center.getLogText());
        logArea.setCaretPosition(logArea.getDocument().getLength());

        setBar(receptionBar, center.getReceptionSize(), Center.RECEPTION_MAX);
        setBar(storageBar, center.getStorageSize(), Center.STORAGE_MAX);
        setBar(classificationBar, center.getClassificationSize(), Center.CLASSIFY_MAX);
        setBar(packingBar, center.getPackingSize(), Center.PACKING_MAX);
        setBar(dispatchBar, center.getDispatchSize(), Center.DISPATCH_MAX);

        receptionInfo.setText(center.getReceptionSize() + " / " + Center.RECEPTION_MAX);
        storageInfo.setText(center.getStorageSize() + " / " + Center.STORAGE_MAX);
        classificationInfo.setText(center.getClassificationSize() + " / " + Center.CLASSIFY_MAX);
        packingInfo.setText(center.getPackingSize() + " / " + Center.PACKING_MAX);
        dispatchInfo.setText(center.getDispatchSize() + " / " + Center.DISPATCH_MAX);

        if (center.isRunning() && center.isPaused()) {
            statusLabel.setText("En pausa");
        } else if (center.isRunning()) {
            statusLabel.setText("En marcha");
        } else if (hasAlive()) {
            statusLabel.setText("Deteniendo");
        } else {
            statusLabel.setText("En espera");
        }

        boolean alive = hasAlive();
        styleButton(startButton, !alive && !center.isRunning(), GREEN);
        styleButton(pauseButton, center.isRunning() && !center.isPaused(), AMBER);
        styleButton(resumeButton, center.isRunning() && center.isPaused(), TEAL);
        styleButton(stopButton, center.isRunning() || alive, RED);
        styleButton(restartButton, true, INK);
        styleButton(statsButton, true, CLAY);
    }

    private void setBar(JProgressBar bar, int value, int max) {
        bar.setMaximum(max);
        bar.setValue(value);
        bar.setString(value + " / " + max);
    }
}