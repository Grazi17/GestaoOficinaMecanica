package thread;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import javax.swing.JLabel;
import javax.swing.SwingUtilities;

public class RelogioThread extends Thread {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private final JLabel lblRelogio;
    private volatile boolean executando = true;

    public RelogioThread(JLabel lblRelogio) {
        super("RelogioThread");
        this.lblRelogio = lblRelogio;
        setDaemon(true);
    }

    @Override
    public void run() {
        while (executando) {
            String dataHora = LocalDateTime.now().format(FORMATO);
            SwingUtilities.invokeLater(() -> {
                if (lblRelogio != null) {
                    lblRelogio.setText(dataHora);
                }
            });

            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                if (!executando) {
                    break;
                }
            }
        }
    }

    public void parar() {
        this.executando = false;
        this.interrupt();
    }
}