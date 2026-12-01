package br.infnet.doacoes.servico;

import br.infnet.doacoes.csv.BaseDados;
import br.infnet.doacoes.model.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** UC04 - Catalogar Equipamento e UC05 - Consultar Estoque Disponível. */
public class CatalogoService {
    private final BaseDados base;
    private final ListaEsperaService listaEspera;

    public CatalogoService(BaseDados base, ListaEsperaService listaEspera) {
        this.base = base;
        this.listaEspera = listaEspera;
    }

    /** UC04; A2: um item com N unidades gera N equipamentos. MR02: avisa a lista de espera da categoria. */
    public List<Equipamento> catalogar(Long itemId, Long voluntarioId, DadosCatalogacao dados) {
        base.usuario(voluntarioId, VoluntarioTriagem.class);
        ItemDoacao item = base.itemDoacao(itemId);
        if (item.getStatus() != StatusItemDoacao.APROVADO) {
            throw new RegraNegocioException("Só item aprovado na triagem é catalogado (RN01). Item " + itemId
                    + " está " + item.getStatus() + ".");
        }
        validar(dados);
        base.categoria(dados.categoriaId());
        Triagem triagem = base.triagemDoItem(itemId).orElseThrow();
        List<Equipamento> novos = new ArrayList<>();
        for (int i = 0; i < item.getQuantidade(); i++) {
            Equipamento e = new Equipamento(base.proximoCodigo("EQ", base.equipamentos, Equipamento::getCodigo),
                    dados.tipo(), dados.funcionalidade(), dados.marca(), triagem.getEstadoConservacao(),
                    dados.classificacaoUso(), LocalDate.now(), StatusEquipamento.DISPONIVEL,
                    dados.categoriaId(), itemId, voluntarioId, null);
            base.equipamentos.add(e);
            novos.add(e);
        }
        item.marcarCatalogado();
        base.doacaoDoItem(item).atualizarStatus();
        base.salvar();
        listaEspera.verificarDisponibilidade(dados.categoriaId());
        return novos;
    }

    /** UC05; RN02: somente equipamentos DISPONIVEL. A2: filtro vazio lista tudo. */
    public List<Equipamento> consultarEstoque(FiltroEstoque filtro) {
        return base.equipamentos.stream().filter(e -> e.atende(filtro)).toList();
    }

    /** UC05 - passo 4 e UC06 - passo 2: quantidade disponível por categoria. */
    public Map<Long, Long> disponibilidadePorCategoria() {
        Map<Long, Long> mapa = new TreeMap<>();
        base.categorias.forEach(c -> mapa.put(c.getId(), base.contarDisponiveis(c.getId())));
        return mapa;
    }

    /** UC04 - A1: atributos obrigatórios ausentes. */
    private void validar(DadosCatalogacao d) {
        List<String> faltando = new ArrayList<>();
        if (d.tipo() == null || d.tipo().isBlank()) faltando.add("tipo");
        if (d.funcionalidade() == null || d.funcionalidade().isBlank()) faltando.add("funcionalidade");
        if (d.categoriaId() == null) faltando.add("categoria");
        if (d.classificacaoUso() == null || d.classificacaoUso().isBlank()) faltando.add("classificação de uso");
        if (!faltando.isEmpty()) throw new RegraNegocioException("Campos obrigatórios ausentes: " + faltando);
    }
}
