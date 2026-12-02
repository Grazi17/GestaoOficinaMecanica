package service;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class LogService {

    private static final String CAMINHO_LOG = "logs/sistema_oficina.log";
    private static final DateTimeFormatter DATA_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter HORA_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    public static synchronized void registrar(String operacao, String entidade, String idRegistro,
                                              String resultado, String descricao) {
        try {
            File arquivo = new File(CAMINHO_LOG);
            File pasta = arquivo.getParentFile();
            if (pasta != null && !pasta.exists()) {
                pasta.mkdirs();
            }

            LocalDateTime agora = LocalDateTime.now();
            String linha = String.format(
                "[%s %s] | OPERACAO: %s | ENTIDADE: %s | ID: %s | RESULTADO: %s | DESCRICAO: %s",
                agora.format(DATA_FMT),
                agora.format(HORA_FMT),
                operacao,
                entidade,
                idRegistro,
                resultado,
                descricao
            );

            try (BufferedWriter bw = new BufferedWriter(new FileWriter(arquivo, true))) {
                bw.write(linha);
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("Aviso: falha ao gravar arquivo de log: " + e.getMessage());
        }
    }

    public static void registrarErro(String operacao, String entidade, String idRegistro, Exception ex) {
        String origem = (ex.getStackTrace().length > 0) ? ex.getStackTrace()[0].toString() : "Desconhecida";
        String detalhes = ex.getClass().getSimpleName() + ": " + ex.getMessage() + " (Origem: " + origem + ")";
        registrar(operacao, entidade, idRegistro, "ERRO", detalhes);
    }
}