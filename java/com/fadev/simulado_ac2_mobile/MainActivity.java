package com.fadev.simulado_ac2_mobile;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

/**
 * Classe principal que gerencia a tela de cadastro, listagem e filtros de tarefas.
 */
public class MainActivity extends AppCompatActivity {
    // Referência para o banco de dados Firebase Firestore
    private FirebaseFirestore db;
    
    // Componentes de interface (UI)
    private EditText edtTitulo, edtDisciplina, edtData, edtDescricao;
    private Spinner spnPrioridade, spnFiltro;
    private CheckBox chkConcluida;
    private RecyclerView recyclerTarefas;
    
    // Lista local que armazena as tarefas vindas do Firebase
    private List<Tarefa> listaTarefas = new ArrayList<>();
    
    // Adapter responsável por converter a lista de objetos Tarefa em itens visíveis na tela
    private TarefaAdapter adapter;
    
    // Variável para controlar se estamos editando uma tarefa existente ou criando uma nova
    private Tarefa tarefaEditando = null;

    // Opções de texto para os componentes de seleção (Spinner)
    private final String[] prioridades = {"Baixa", "Média", "Alta"};
    private final String[] filtros = {"Todas", "Baixa", "Média", "Alta"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Habilita o design de borda a borda (tela cheia)
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        
        // Ajusta o padding para não sobrepor as barras do sistema (status e navegação)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Inicializa a instância do Firebase Firestore
        db = FirebaseFirestore.getInstance();

        // Faz a ligação entre as variáveis Java e os elementos definidos no XML (layout)
        edtTitulo = findViewById(R.id.editTitulo);
        edtDisciplina = findViewById(R.id.editDisciplina);
        edtData = findViewById(R.id.editData);
        edtDescricao = findViewById(R.id.editDescricao);
        spnPrioridade = findViewById(R.id.spinnerPrioridade);
        spnFiltro = findViewById(R.id.spinnerFiltro);
        chkConcluida = findViewById(R.id.checkConcluida);

        // Configuração do RecyclerView (Lista de tarefas)
        recyclerTarefas = findViewById(R.id.recyclerTarefas);
        recyclerTarefas.setLayoutManager(new LinearLayoutManager(this)); // Define a exibição linear (um abaixo do outro)
        adapter = new TarefaAdapter(listaTarefas);
        recyclerTarefas.setAdapter(adapter);

        // Preenche os Spinners com as opções de prioridade e filtro definidas nos arrays
        spnPrioridade.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, prioridades));
        spnFiltro.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, filtros));

        // Define a ação de clique no botão "Salvar"
        findViewById(R.id.btnSalvar).setOnClickListener(v -> salvarTarefa());

        // Define um "ouvinte" para quando o usuário mudar o filtro de prioridade
        spnFiltro.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                // Sempre que o filtro muda, recarregamos a lista do Firebase
                carregarTarefas();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // Carrega as tarefas pela primeira vez ao abrir o app
        carregarTarefas();
    }

    /**
     * Busca as tarefas no Firebase Firestore aplicando o filtro selecionado no Spinner.
     */
    private void carregarTarefas() {
        String filtroSelecionado = spnFiltro.getSelectedItem() != null ? spnFiltro.getSelectedItem().toString() : "Todas";
        
        // Cria uma consulta básica na coleção "tarefas"
        Query query = db.collection("tarefas");

        // Se o filtro não for "Todas", adiciona uma regra de "onde prioridade é igual a..."
        if (!filtroSelecionado.equals("Todas")) {
            query = query.whereEqualTo("prioridade", filtroSelecionado);
        }

        // Executa a busca no banco de dados
        query.get().addOnSuccessListener(queryDocumentSnapshots -> {
            listaTarefas.clear(); // Limpa a lista atual para não duplicar dados
            for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                // Converte o documento do Firebase em um objeto da classe Tarefa
                Tarefa t = doc.toObject(Tarefa.class);
                t.setId(doc.getId()); // Salva o ID gerado pelo Firebase no objeto
                listaTarefas.add(t);
            }
            // Avisa o adapter que os dados mudaram para ele redesenhar a lista na tela
            adapter.notifyDataSetChanged();
        });

        // Define a ação para quando o usuário clica em um item da lista (Clique Curto)
        adapter.setOnItemClickListener(tarefa -> {
            // Preenche os campos do formulário com os dados da tarefa selecionada para edição
            edtTitulo.setText(tarefa.getTitulo());
            edtDisciplina.setText(tarefa.getDisciplina());
            edtData.setText(tarefa.getDataEntrega());
            edtDescricao.setText(tarefa.getDescricao());
            chkConcluida.setChecked(tarefa.isConcluida());

            // Seleciona a prioridade correta no Spinner
            for (int i = 0; i < prioridades.length; i++) {
                if (prioridades[i].equals(tarefa.getPrioridade())) {
                    spnPrioridade.setSelection(i);
                    break;
                }
            }

            // Guarda qual tarefa está sendo editada e muda o texto do botão
            tarefaEditando = tarefa;
            ((Button) findViewById(R.id.btnSalvar)).setText("Atualizar Tarefa");
        });
    }

    /**
     * Limpa todos os campos de entrada e reseta o estado de edição.
     */
    private void limparCampos() {
        edtTitulo.setText("");
        edtDisciplina.setText("");
        edtData.setText("");
        edtDescricao.setText("");
        chkConcluida.setChecked(false);
        spnPrioridade.setSelection(0);
        tarefaEditando = null;
        ((Button) findViewById(R.id.btnSalvar)).setText("Salvar Tarefa");
    }

    /**
     * Valida os dados e salva ou atualiza a tarefa no Firebase Firestore.
     */
    private void salvarTarefa() {
        // Captura os textos digitados pelo usuário
        String titulo = edtTitulo.getText().toString().trim();
        String disciplina = edtDisciplina.getText().toString().trim();
        String data = edtData.getText().toString().trim();
        String descricao = edtDescricao.getText().toString().trim();
        String prioridade = spnPrioridade.getSelectedItem().toString();
        boolean concluida = chkConcluida.isChecked();

        // Validações mínimas exigidas pelo enunciado
        if (titulo.isEmpty() || disciplina.isEmpty() || data.isEmpty()) {
            Toast.makeText(this, "Título, Disciplina e Data são obrigatórios!", Toast.LENGTH_LONG).show();
            return;
        }

        // Se tarefaEditando for null, significa que é um novo cadastro
        if (tarefaEditando == null) {
            Tarefa tarefa = new Tarefa(null, titulo, disciplina, data, prioridade, descricao, concluida);
            // Adiciona um novo documento na coleção "tarefas"
            db.collection("tarefas").add(tarefa).addOnSuccessListener(doc -> {
                tarefa.setId(doc.getId());
                Toast.makeText(this, "Tarefa salva!", Toast.LENGTH_SHORT).show();
                limparCampos();
                carregarTarefas(); // Atualiza a lista
            });
        } else {
            // Se não for null, atualiza os dados do objeto existente
            tarefaEditando.setTitulo(titulo);
            tarefaEditando.setDisciplina(disciplina);
            tarefaEditando.setDataEntrega(data);
            tarefaEditando.setDescricao(descricao);
            tarefaEditando.setPrioridade(prioridade);
            tarefaEditando.setConcluida(concluida);

            // Grava as alterações no documento específico no Firebase usando o ID
            db.collection("tarefas").document(tarefaEditando.getId())
                    .set(tarefaEditando)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Tarefa atualizada!", Toast.LENGTH_SHORT).show();
                        limparCampos();
                        carregarTarefas(); // Atualiza a lista
                    });
        }
    }
}