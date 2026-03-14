package com.example.minishooter;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    FrameLayout mainContainer;
    GameView gameView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mainContainer = findViewById(R.id.mainContainer);
        showMenu();
    }

    // Show main menu
    private void showMenu() {
        View menuView = LayoutInflater.from(this)
                .inflate(R.layout.menu_layout, null);

        Button btnStart = menuView.findViewById(R.id.btnStart);
        Button btnExit = menuView.findViewById(R.id.btnExit);

        btnStart.setOnClickListener(v -> startGame());
        btnExit.setOnClickListener(v -> finish());

        mainContainer.removeAllViews();
        mainContainer.addView(menuView);
    }

    // Start the game
    private void startGame() {
        gameView = new GameView(this);



        mainContainer.removeAllViews();
        mainContainer.addView(gameView);
    }
}
