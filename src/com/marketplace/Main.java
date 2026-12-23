package com.marketplace;

import com.marketplace.view.LoginFrame;

// Main class: the entry point of the Pre-Loved Marketplace System.
// It only opens the LoginFrame; everything else opens from there.
public class Main {

    public static void main(String[] args) {
        // Start the GUI on the Event Dispatch Thread (Swing standard)
        javax.swing.SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new LoginFrame().setVisible(true);
            }
        });
    }
}
