package com.moviestore.util;

import javax.swing.*;
import java.awt.*;

public class UIUtils {
    public static void showSuccess(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }
}