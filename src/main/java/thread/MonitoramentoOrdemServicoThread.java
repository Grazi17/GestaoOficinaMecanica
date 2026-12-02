package thread;

import java.awt.Color;
import java.util.List;

import javax.swing.JLabel;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

import service.OrdemServicoService;

public class MonitoramentoOrdemServicoThread extends Thread {

    private static final long INTERVALO_MS = 10000;

    private final OrdemServicoService ordemServicoService;
    private final JLabel lblStatusMonitor;
    private final JTextArea txtOrdensAtrasadas;
    private volatile boolean executando = true;

    public MonitoramentoOrdemServicoThread(JLabel lblStatusMonitor, JTextArea txtOrdensAtrasadas) {
        super("MonitoramentoOrdemServicoThread");
        this.ordemServicoService = new OrdemServicoService();
        this.lblStatusMonitor = lblStatusMonitor;
        this.txtOrdensAtrasadas = txtOrdensAtrasadas;
        setDaemon(true);
    }

    @Override
    public void run() {
        while (executando) {
            try {
                List<String> atrasadas = ordemServicoService.buscarOrdensAtrasadas();
                SwingUtilities.invokeLater(() -> atualizarInterface(atrasadas));
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> {
                    if (lblStatusMonitor != null) {
                        lblStatusMonitor.setText("Erro no monitoramento de OS: " + e.getMessage());
                        lblStatusMonitor.setForeground(Color.RED);
                    }
                });
            }

            try {
                Thread.sleep(INTERVALO_MS);
            } catch (InterruptedException e) {
                if (!executando) {
                    break;
                }
            }
        }
    }

    private void atualizarInterface(List<String> atrasadas) {
        if (atrasadas == null || atrasadas.isEmpty()) {
            if (lblStatusMonitor != null) {
                lblStatusMonitor.setText("Monitoramento ativo: nenhuma OS em atraso.");
                lblStatusMonitor.setForeground(new Color(0, 128, 0));
            }
            if (txtOrdensAtrasadas != null) {
                txtOrdensAtrasadas.setText("Todas as ordens de serviço em execução estão dentro do prazo estimado.");
            }
        } else {
            if (lblStatusMonitor != null) {
                lblStatusMonitor.setText("ALERTA: " + atrasadas.size() + " OS ultrapassou o tempo estimado!");
                lblStatusMonitor.setForeground(Color.RED);
            }
            if (txtOrdensAtrasadas != null) {
                StringBuilder sb = new StringBuilder();
                for (String item : atrasadas) {
                    sb.append("• ").append(item).append("\n");
                }
                txtOrdensAtrasadas.setText(sb.toString());
            }
        }
    }

    public void parar() {
        this.executando = false;
        this.interrupt();
    }
}