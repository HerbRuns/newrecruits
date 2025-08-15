package com.herbruns.newrecruits.features.NewMemberScanner;

import net.runelite.client.ui.PluginPanel;

import javax.swing.*;
import java.awt.*;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Consumer;

public class NewMemberScannerPanel extends PluginPanel {
    private final Set<PlayerRow> rows = new HashSet<>();
    private final Consumer<String> removeCallback;
    private final JPanel tablePanel;

    public NewMemberScannerPanel(Consumer<String> removeCallback)
    {
        super(false); // disable wrapping layout
        this.removeCallback = removeCallback;

        setLayout(new BorderLayout());

        // Scroll panel to allow scrolling when table grows
        tablePanel = new JPanel();
        tablePanel.setLayout(new GridBagLayout());

        JScrollPane scrollPane = new JScrollPane(tablePanel);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        add(scrollPane, BorderLayout.CENTER);

        // Header row
        addHeader();
    }

    private void addHeader()
    {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = 0;
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;

        tablePanel.add(new JLabel("Name"), getCellConstraints(0, 0));
        tablePanel.add(new JLabel("Level"), getCellConstraints(1, 0));
        tablePanel.add(new JLabel("Action"), getCellConstraints(2, 0));
    }

    public void addPlayer(String name, int level, Runnable onRemove)
    {
        int rowIndex = rows.size() + 1; // +1 because row 0 is header

        JButton removeButton = new JButton("X");
        removeButton.addActionListener(e -> removeCallback.accept(name));

        tablePanel.add(new JLabel(name), getCellConstraints(0, rowIndex));
        tablePanel.add(new JLabel(String.valueOf(level)), getCellConstraints(1, rowIndex));
        tablePanel.add(removeButton, getCellConstraints(2, rowIndex));

        rows.add(new PlayerRow(name, level, removeButton));
        refreshTable();
    }

    public void removePlayer(String name)
    {
        rows.removeIf(row -> row.name.equals(name));
        rebuildTable();
    }

    private void rebuildTable()
    {
        tablePanel.removeAll();
        addHeader();

        int rowIndex = 1;
        for (PlayerRow row : rows)
        {
            tablePanel.add(new JLabel(row.name), getCellConstraints(0, rowIndex));
            tablePanel.add(new JLabel(String.valueOf(row.level)), getCellConstraints(1, rowIndex));
            tablePanel.add(row.actionButton, getCellConstraints(2, rowIndex));
            rowIndex++;
        }
        refreshTable();
    }

    private void refreshTable()
    {
        tablePanel.revalidate();
        tablePanel.repaint();
    }

    private GridBagConstraints getCellConstraints(int col, int row)
    {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = col;
        gbc.gridy = row;
        gbc.weightx = (col == 0) ? 0.6 : 0.2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        return gbc;
    }

    private static class PlayerRow
    {
        String name;
        int level;
        JButton actionButton;

        PlayerRow(String name, int level, JButton actionButton)
        {
            this.name = name;
            this.level = level;
            this.actionButton = actionButton;
        }
    }
}