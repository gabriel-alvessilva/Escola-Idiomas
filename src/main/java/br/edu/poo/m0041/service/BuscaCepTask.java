package br.edu.poo.m0041.service;

import br.edu.poo.m0041.exception.CepInvalidoException;
import br.edu.poo.m0041.model.Endereco;

/**
 * THREAD: a consulta HTTP roda em uma thread separada (Runnable),
 * enquanto a thread principal mostra "Buscando CEP..." na tela.
 * Se a rede falhar, tenta de novo até MAX_TENTATIVAS vezes.
 */
public class BuscaCepTask implements Runnable {

    private static final int MAX_TENTATIVAS = 3;
    private static final long PAUSA_ENTRE_TENTATIVAS_MS = 700;

    private final ViaCepService servico;
    private final String cep;
    private volatile Endereco resultado;
    private volatile Exception erro;
    private volatile int tentativas;

    public BuscaCepTask(ViaCepService servico, String cep) {
        this.servico = servico;
        this.cep = cep;
    }

    @Override
    public void run() {
        for (int i = 1; i <= MAX_TENTATIVAS; i++) {
            tentativas = i;
            try {
                resultado = servico.buscar(cep);
                erro = null;
                return;
            } catch (CepInvalidoException e) {
                erro = e; // CEP inexistente: repetir não adianta
                return;
            } catch (InterruptedException e) {
                erro = e;
                Thread.currentThread().interrupt();
                return;
            } catch (Exception e) {
                erro = e; // falha de rede: tenta de novo
                if (i < MAX_TENTATIVAS) {
                    try {
                        Thread.sleep(PAUSA_ENTRE_TENTATIVAS_MS);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
            }
        }
    }

    public Endereco getResultado() { return resultado; }
    public Exception getErro() { return erro; }
    public int getTentativas() { return tentativas; }
}
