package com.fadev.simulado_ac2_mobile;

import android.app.AlertDialog;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

/**
 * Adapter responsável por gerenciar a exibição das tarefas no RecyclerView.
 * Ele faz a ponte entre a lista de objetos 'Tarefa' e a interface visual.
 */
public class TarefaAdapter extends RecyclerView.Adapter<TarefaAdapter.ViewHolder> {
    
    // Lista de tarefas que serão exibidas
    private List<Tarefa> tarefas;

    /**
     * Interface para escutar eventos de clique nos itens da lista.
     * Isso permite que a MainActivity saiba quando um item foi clicado.
     */
    public interface OnItemClickListener {
        void onItemClick(Tarefa tarefa);
    }

    private OnItemClickListener listener;

    /**
     * Método para definir quem vai ouvir os cliques nos itens.
     */
    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    // Construtor do Adapter que recebe a lista de tarefas inicial
    public TarefaAdapter(List<Tarefa> tarefas) {
        this.tarefas = tarefas;
    }

    /**
     * Chamado quando o RecyclerView precisa criar um novo item visual na tela.
     */
    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        // Infla (carrega) um layout padrão do Android (simple_list_item_1).
        // Esse layout contém apenas um TextView (text1), evitando a criação de um XML extra.
        View v = LayoutInflater.from(parent.getContext()).inflate(android.R.layout.simple_list_item_1, parent, false);
        return new ViewHolder(v);
    }

    /**
     * Chamado para preencher os dados de uma tarefa em um item específico da lista.
     */
    @Override
    public void onBindViewHolder(ViewHolder holder, int pos) {
        // Pega a tarefa na posição atual da lista
        Tarefa t = tarefas.get(pos);

        // Formata o status para um texto amigável
        String status = t.isConcluida() ? "Concluída" : "Pendente";
        
        // Monta uma string única combinando todas as informações exigidas pelo projeto
        String textoLista = "Título: " + t.getTitulo() + "\n" +
                "Disciplina: " + t.getDisciplina() + "\n" +
                "Entrega: " + t.getDataEntrega() + "\n" +
                "Prioridade: " + t.getPrioridade() + " | Status: " + status;

        // Define o texto formatado no TextView do item
        holder.txtInformacoes.setText(textoLista);

        /**
         * Configura o clique curto no item.
         * Quando clicado, avisa o listener (MainActivity) para carregar os dados para edição.
         */
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(t);
            }
        });

        /**
         * Configura o clique longo no item.
         * Exibe um diálogo de confirmação para exclusão da tarefa.
         */
        holder.itemView.setOnLongClickListener(v -> {
            new AlertDialog.Builder(v.getContext())
                    .setTitle("Excluir Tarefa")
                    .setMessage("Tem certeza que deseja excluir esta tarefa?")
                    .setPositiveButton("Sim", (dialog, which) -> {
                        // Se clicar em sim, chama o método para deletar no Firebase
                        deletarTarefa(t.getId(), holder.getAdapterPosition(), v);
                    })
                    .setNegativeButton("Não", null)
                    .show();
            return true; // Retorna true para indicar que o evento de clique longo foi consumido
        });
    }

    /**
     * Remove o documento da tarefa do Firebase Firestore e atualiza a lista na tela.
     */
    private void deletarTarefa(String idDocumento, int position, View view) {
        // Acessa o Firebase, busca a coleção 'tarefas', aponta para o documento pelo ID e deleta
        FirebaseFirestore.getInstance().collection("tarefas")
                .document(idDocumento)
                .delete()
                .addOnSuccessListener(aVoid -> {
                    // Se deletou com sucesso no banco, remove da lista local
                    tarefas.remove(position);
                    // Notifica o adapter que um item foi removido para ele atualizar a animação na tela
                    notifyItemRemoved(position);
                    Toast.makeText(view.getContext(), "Tarefa deletada!", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(view.getContext(), "Erro ao deletar no servidor", Toast.LENGTH_SHORT).show();
                });
    }

    /**
     * Retorna a quantidade total de itens na lista.
     */
    @Override
    public int getItemCount() {
        return tarefas.size();
    }

    /**
     * Classe interna que mantém as referências para os componentes visuais de cada item da lista.
     */
    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtInformacoes;

        public ViewHolder(View itemView) {
            super(itemView);
            // Faz a ligação com o TextView padrão (id text1) do layout nativo do Android
            txtInformacoes = itemView.findViewById(android.R.id.text1);
        }
    }
}
