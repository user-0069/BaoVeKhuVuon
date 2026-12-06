package com.team.gardendefense.controller;

import com.team.gardendefense.view.renderer.GamePanel;

import java.awt.Point;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;

public class InputHandler extends MouseAdapter implements KeyListener, MouseWheelListener {
    private GameManager gm;
    private GamePanel gamePanel;

    public InputHandler(GameManager gm, GamePanel gamePanel) {
        this.gm = gm;
        this.gamePanel = gamePanel;
    }

    private void updateMousePosition(MouseEvent e) {
        Point gamePoint = gamePanel.screenToGameCoordinates(e.getX(), e.getY());
        gm.setMousePosition(gamePoint.x, gamePoint.y);
    }

    @Override
    public void mousePressed(MouseEvent e) {
        updateMousePosition(e);
        if (e.getButton() == MouseEvent.BUTTON3) {
            gm.handleRightClick(gm.getMouseX(), gm.getMouseY());
            return;
        }
        gm.handleMousePressed(gm.getMouseX(), gm.getMouseY());
        gm.handleClick(gm.getMouseX(), gm.getMouseY());
    }

    @Override
    public void mouseMoved(MouseEvent e) {
        updateMousePosition(e);
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        updateMousePosition(e);
        gm.handleMouseDragged(gm.getMouseX(), gm.getMouseY());
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        updateMousePosition(e);
        gm.handleMouseReleased(gm.getMouseX(), gm.getMouseY());
    }

    @Override
    public void mouseWheelMoved(MouseWheelEvent e) {
        Point gamePoint = gamePanel.screenToGameCoordinates(e.getX(), e.getY());
        gm.handleMouseWheel(e.getWheelRotation(), gamePoint.x, gamePoint.y);
    }
    
    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();
        if (e.isControlDown() && e.isShiftDown() && code == KeyEvent.VK_N) {
            gm.openLevelEditor();
            return;
        }
        if (code == KeyEvent.VK_1 || code == KeyEvent.VK_NUMPAD1 || code == KeyEvent.VK_F) {
            gm.activateIceShroom();
            return;
        }
        if (code == KeyEvent.VK_2 || code == KeyEvent.VK_NUMPAD2 || code == KeyEvent.VK_C) {
            gm.activateChocolate();
            return;
        }
        if (code == KeyEvent.VK_3 || code == KeyEvent.VK_NUMPAD3 || code == KeyEvent.VK_S) {
            gm.toggleShovel();
            return;
        }
        if (code == KeyEvent.VK_4 || code == KeyEvent.VK_NUMPAD4 || code == KeyEvent.VK_M) {
            gm.activateLawnMowerItem();
            return;
        }
        gm.handleKeyPress(code);
    }
    
    @Override
    public void keyReleased(KeyEvent e) {}
    
    @Override
    public void keyTyped(KeyEvent e) {}
}
