package net.yasla.irremote;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.content.Context;
import android.hardware.ConsumerIrManager;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import java.util.Arrays;

public class MainActivity extends AppCompatActivity {
    private ConsumerIrManager cirManager;
    private final int IR_FREQUENCY = 56000; // 38000 или 56000, работает с обеими
    private Button btnStartGame;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Инициализация кнопки
        btnStartGame = findViewById(R.id.btnStartGame);

        // Получение сервиса ИК-порта
        cirManager = (ConsumerIrManager) getSystemService(Context.CONSUMER_IR_SERVICE);

        // Проверка наличия ИК-порта
        if (!cirManager.hasIrEmitter()) {
            showError("ИК-порт недоступен");
            return;
        }

        // Установка обработчика клика
        btnStartGame.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendStartGame();
            }
        });
    }

    // Функция отправки сигнала
    private void sendCommand(int[] pattern) {
        if (cirManager.hasIrEmitter()) {
            try {
                cirManager.transmit(IR_FREQUENCY, pattern);
                Toast.makeText(this, "Команда отправлена", Toast.LENGTH_SHORT).show();
                Log.d("IR_DEBUG", "Sent command: " + Arrays.toString(pattern));
            } catch (Exception e) {
                Log.e("IR_DEBUG", "Ошибка передачи", e);
            }
        } else {
            showError("Не удалось отправить сигнал");
        }
    }

    // Команда старта игры
    private void sendStartGame() {
        // нечетные - длительность импульса, четные - длительность
        final int[] pattern = {
                // Заголовок (2400 микросекунд)
                2400, 600,

                // Байт 1 (0x83 - команда, b10000011)
                1200, 600,
                600, 600,
                600, 600,
                600, 600,
                600, 600,
                600, 600,
                1200, 600,
                1200, 600,

                // Байт 2 (0x05 - новая игра, b00000101)
                600, 600,
                600, 600,
                600, 600,
                600, 600,
                600, 600,
                1200, 600,
                600, 600,
                1200, 600,

                // Байт 3 (0xE8 - конец пакета, b11101000)
                1200, 600,
                1200, 600,
                1200, 600,
                600, 600,
                1200, 600,
                600, 600,
                600, 600,
                600, 600,
        };

        sendCommand(pattern);
    }

    // Обработка ошибок
    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
}