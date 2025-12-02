/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author **/



import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import static javax.swing.WindowConstants.EXIT_ON_CLOSE;
class Process {
    int id, arrivalTime, burstTime, priority;
    int waitingTime, turnaroundTime, responseTime, startTime, completionTime;

    public Process(int id, int arrivalTime, int burstTime, int priority) {
        this.id = id;
        this.arrivalTime = arrivalTime;
        this.burstTime = burstTime;
        this.priority = priority;
    }
}

public class PrioritySchedulingGUI1 extends JFrame {
    private JTextField numField;
    private JButton submitButton, calculateButton;
    private JPanel inputPanel;
    private JTable table;
    private DefaultTableModel tableModel;
    private JPanel ganttPanel;
    private java.util.List<Process> processes = new ArrayList<>();
    private java.util.List<JTextField[]> inputFields = new ArrayList<>();

    public PrioritySchedulingGUI1() {
        setTitle("Priority Scheduling (Non-Preemptive)");
        setSize(900, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(240, 248, 255)); // خلفية فاتحة

        setLayout(new BorderLayout(10, 10));

        // Top Panel
        JPanel topPanel = new JPanel();
        topPanel.setBackground(new Color(100, 150, 210));
        topPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 15, 10));
        topPanel.add(new JLabel("Enter number of processes: "));
        numField = new JTextField(5);
        topPanel.add(numField);
        submitButton = new JButton("Submit");
        styleButton(submitButton);
        topPanel.add(submitButton);
        add(topPanel, BorderLayout.NORTH);

        // Center Panel for input
        inputPanel = new JPanel();
        inputPanel.setLayout(new BoxLayout(inputPanel, BoxLayout.Y_AXIS));
        inputPanel.setBackground(Color.white);
        JScrollPane scroll = new JScrollPane(inputPanel);
        scroll.setBorder(BorderFactory.createTitledBorder("Processes Input"));
        add(scroll, BorderLayout.CENTER);

        // Bottom Button
        calculateButton = new JButton("Calculate");
        styleButton(calculateButton);
        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(new Color(100, 150, 210));
        bottomPanel.add(calculateButton);
        add(bottomPanel, BorderLayout.SOUTH);

        submitButton.addActionListener(e -> drawInputRows());
        calculateButton.addActionListener(e -> calculateAndDisplay());
    }

    private void styleButton(JButton btn) {
        btn.setBackground(new Color(70, 130, 180));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Arial", Font.BOLD, 13));
    }

    private void drawInputRows() {
        inputPanel.removeAll();
        processes.clear();
        inputFields.clear();

        try {
            int n = Integer.parseInt(numField.getText());
            for (int i = 0; i < n; i++) {
                JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 5));
                row.setBackground(Color.white);
                JLabel label = new JLabel("P" + i + ": ");
                JTextField at = createInputField();
                JTextField bt = createInputField();
                JTextField pr = createInputField();
                row.add(label);
                row.add(new JLabel("Arrival Time:")); row.add(at);
                row.add(new JLabel("Burst Time:"));   row.add(bt);
                row.add(new JLabel("Priority:"));      row.add(pr);
                inputPanel.add(row);
                processes.add(new Process(i, -1, -1, -1));
                inputFields.add(new JTextField[]{at, bt, pr});
            }
            inputPanel.revalidate();
            inputPanel.repaint();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid number.");
        }
    }

    private JTextField createInputField() {
        JTextField field = new JTextField(5);
        field.setMaximumSize(new Dimension(60, 25));
        return field;
    }

    private void calculateAndDisplay() {
        for (int i = 0; i < processes.size(); i++) {
            try {
                JTextField[] fields = inputFields.get(i);
                processes.get(i).arrivalTime = Math.max(0, Integer.parseInt(fields[0].getText()));
                processes.get(i).burstTime = Math.max(0, Integer.parseInt(fields[1].getText()));
                processes.get(i).priority = Math.max(0, Integer.parseInt(fields[2].getText()));
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Please fill valid data for all fields.");
                return;
            }
        }

        processes.sort(Comparator.comparingInt(p -> p.arrivalTime));
        int time = 0;
        java.util.List<Process> completed = new ArrayList<>();
        while (completed.size() < processes.size()) {
            Process selected = null;
            for (Process p : processes) {
                if (!completed.contains(p) && p.arrivalTime <= time) {
                    if (selected == null || p.priority < selected.priority) selected = p;
                }
            }
            if (selected == null) {
                time++;
            } else {
                selected.startTime = time;
                selected.completionTime = time + selected.burstTime;
                selected.turnaroundTime = selected.completionTime - selected.arrivalTime;
                selected.waitingTime = selected.turnaroundTime - selected.burstTime;
                selected.responseTime = selected.startTime - selected.arrivalTime;
                time = selected.completionTime;
                completed.add(selected);
            }
        }

        showResults(completed);
    }

    private void showResults(List<Process> completed) {
        JFrame resultFrame = new JFrame("Scheduling Results");
        resultFrame.setSize(900, 500);
        resultFrame.setLayout(new BorderLayout());

        String[] cols = {"Process", "Arrival", "Burst", "Priority", "Start", "Complete", "Waiting", "Turnaround", "Response"};
        tableModel = new DefaultTableModel(cols, 0);
        table = new JTable(tableModel);
        table.setRowHeight(25);
        table.setFont(new Font("Arial", Font.PLAIN, 13));

        double totalWT = 0, totalTAT = 0, totalRT = 0;
        for (Process p : completed) {
            tableModel.addRow(new Object[]{"P" + p.id, p.arrivalTime, p.burstTime, p.priority, p.startTime, p.completionTime, p.waitingTime, p.turnaroundTime, p.responseTime});
            totalWT += p.waitingTime;
            totalTAT += p.turnaroundTime;
            totalRT += p.responseTime;
        }
        double n = completed.size();
        tableModel.addRow(new Object[]{"Avg", "-", "-", "-", "-", "-", totalWT / n, totalTAT / n, totalRT / n});
        resultFrame.add(new JScrollPane(table), BorderLayout.CENTER);

        ganttPanel = new GanttChartPanel(completed);
        resultFrame.add(ganttPanel, BorderLayout.SOUTH);
        resultFrame.setVisible(true);
    }

    class GanttChartPanel extends JPanel {
        List<Process> processes;
        public GanttChartPanel(List<Process> processes) {
            this.processes = processes;
            setPreferredSize(new Dimension(800, 100));
            setBackground(Color.white);
        }

        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            int x = 10;
            for (Process p : processes) {
                int width = p.burstTime * 25;
                g.setColor(new Color(100, 150, 210));
                g.fillRect(x, 30, width, 30);
                g.setColor(Color.black);
                g.drawRect(x, 30, width, 30);
                g.drawString("P" + p.id, x + width / 2 - 10, 50);
                g.drawString(String.valueOf(p.startTime), x - 5, 70);
                x += width;
            }
            g.drawString(String.valueOf(processes.get(processes.size() - 1).completionTime), x - 5, 70);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PrioritySchedulingGUI1().setVisible(true));
    }
}
