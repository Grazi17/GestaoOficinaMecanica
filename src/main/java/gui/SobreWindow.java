package gui;

import java.awt.BorderLayout;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class SobreWindow extends JFrame {

    private static final long serialVersionUID = 1L;

    public SobreWindow() {
        setTitle("Sobre o Sistema");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(440, 230);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JLabel lblInfo = new JLabel(
            "<html><center>" +
            "<h2>Gestão de Oficina Mecânica</h2>" +
            "UTFPR - Campus Ponta Grossa<br>" +
            "Tecnologia em Análise e Desenvolvimento de Sistemas<br>" +
            "Disciplina: Orientação a Objetos 2<br><br>" +
            "Alunas: Fernanda Michelis Mantuani e Grazieli Geovana Haas<br>" +
            "Arquitetura em Camadas | JDBC PostgreSQL | Threads | XLS | Logs" +
            "</center></html>",
            SwingConstants.CENTER
        );
        lblInfo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblInfo.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        add(lblInfo, BorderLayout.CENTER);

        JPanel panelSul = new JPanel();
        JButton btnOk = new JButton("OK");
        btnOk.addActionListener(e -> dispose());
        panelSul.add(btnOk);
        add(panelSul, BorderLayout.SOUTH);
    }
}