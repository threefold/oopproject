package com.marketplace;

import com.marketplace.view.LaunchFrame;

// Main class: the entry point of the Pre-Loved Marketplace System.
// It only opens the LaunchFrame where the user picks Login or Register.
public class Main {

    public static void main(String[] args) {
        // Start the GUI on the Event Dispatch Thread (Swing standard)
        javax.swing.SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new LaunchFrame().setVisible(true);
            }
        });
    }
}
