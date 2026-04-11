package docStudio;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.util.function.Consumer;

public class BuildService {

	private Process serveProcess;
	private File selectedDir; 
	
    public void build(File dir, Consumer<String> logCallback, Runnable onSuccess) {

        new Thread(() -> {
            try {
                ProcessBuilder pb = new ProcessBuilder("app/generator.exe",dir.getAbsolutePath());
                pb.directory(dir);
                pb.environment().put("PYTHONUTF8", "1");
                pb.environment().put("PYTHONIOENCODING", "utf-8");
                pb.environment().put("NO_COLOR", "1");
                pb.redirectErrorStream(true);

                Process process = pb.start();

                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(process.getInputStream())
                );

                String line;
                while ((line = reader.readLine()) != null) {
                    logCallback.accept(line);
                }

                int exit = process.waitFor();

                if (exit == 0) {
                    logCallback.accept("Build concluído!");
                    onSuccess.run();
                } else {
                    logCallback.accept("Erro no build!");
                }

            } catch (Exception e) {
                logCallback.accept("Erro: " + e.getMessage());
            }
        }).start();
    }
    
    /**
     * Inicia o servidor MkDocs com Hot Reload ativado.
     */
    public void serve(File dir, Consumer<String> logCallback) {
        // Se já houver um servidor rodando, para ele antes de iniciar um novo
        parar(logCallback);

        new Thread(() -> {
            try {

            	ProcessBuilder pb = new ProcessBuilder(
                        "mkdocs", "serve", 
                        "--dev-addr", "127.0.0.1:8000", // Força o servidor local
                        "--watch", "projdocs",      // Vigia a pasta de docs
                        "--watch", "mkdocs.yml"         // Vigia a config
                    );
            	pb.directory(dir);
                
       
                pb.environment().put("PYTHONUTF8", "1");
                pb.environment().put("PYTHONIOENCODING", "utf-8");
                pb.environment().put("NO_COLOR", "1");
                pb.environment().put("MKDOCS_LIVERELOAD_POLL", "1");
                pb.redirectErrorStream(true);

                serveProcess = pb.start();
                logCallback.accept("Servidor MkDocs iniciado...");

                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(serveProcess.getInputStream())
                );

                String line;
                while (serveProcess != null && serveProcess.isAlive() && (line = reader.readLine()) != null) {
                    logCallback.accept(line);
                }

            } catch (Exception e) {
                logCallback.accept("Erro ao iniciar servidor: " + e.getMessage());
            }
        }).start();
    }

    /**
     * Finaliza o processo do servidor se ele estiver ativo.
     */
    public void parar(Consumer<String> logCallback) {
        if (serveProcess != null && serveProcess.isAlive()) {
            logCallback.accept("Encerrando servidor MkDocs...");

            serveProcess.destroy();
            
            // Opcional: Forçar encerramento se não fechar em X tempo
             serveProcess.destroyForcibly();
            
            serveProcess = null;
            logCallback.accept("Servidor parado.");
        }
    }
}