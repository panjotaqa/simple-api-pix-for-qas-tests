package com.example.database.example;

import com.example.database.DatabaseWrapper;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Exemplos de uso do DatabaseWrapper para consultas SQL simples
 */
public class ExemploUsoDatabaseWrapper {

    @Test
    public void exemploConsultaSimples() {
        // 💡 Consulta simples - retorna lista de resultados
        List<Map<String, Object>> usuarios = DatabaseWrapper.query(
            "SELECT * FROM users WHERE email = 'admin@admin.com'"
        );

        assertNotNull(usuarios);
        if (!usuarios.isEmpty()) {
            Map<String, Object> usuario = usuarios.get(0);
            System.out.println(usuario.keySet());
            System.out.println("Email: " + usuario.get("email"));
            System.out.println("Nome: " + usuario.get("role"));
        }
    }

    @Test
    public void exemploConsultaPrimeiraLinha() {
        // 💡 Consulta que retorna apenas a primeira linha
        Map<String, Object> qrCode = DatabaseWrapper.queryFirst(
            "SELECT * FROM pix_qr_codes WHERE status = 'PENDING' LIMIT 1"
        );

        if (qrCode != null) {
            System.out.println("ID: " + qrCode.get("id"));
            System.out.println("Status: " + qrCode.get("status"));
            System.out.println("Amount: " + qrCode.get("amount"));
        }
    }

    @Test
    public void exemploConsultaValorUnico() {
        // 💡 Consulta que retorna um único valor (COUNT, SUM, etc)
        // Usa queryFirst e pega o primeiro valor da primeira coluna
        Map<String, Object> resultado = DatabaseWrapper.queryFirst(
            "SELECT COUNT(*) as total FROM pix_qr_codes WHERE status = 'PENDING'"
        );

        if (resultado != null) {
            Object count = resultado.get("total");
            System.out.println("Total de QRCodes pendentes: " + count);
            assertNotNull(count);
        }
    }

    @Test
    public void exemploConsultaComParametros() {
        // 💡 Consulta com parâmetros usando concatenação (cuidado com SQL injection em produção)
        String email = "admin@admin.com";
        
        List<Map<String, Object>> usuarios = DatabaseWrapper.query(
            "SELECT * FROM users WHERE email = '" + email + "'"
        );

        assertNotNull(usuarios);
        if (!usuarios.isEmpty()) {
            Map<String, Object> usuario = usuarios.get(0);
            assertEquals(email, usuario.get("email"));
        }
    }

    @Test
    public void exemploValidarDadosAposAPI() {
        // 💡 Após criar um QRCode via API, valida no banco
        String qrCodeId = "pix_charabc123456789";
        
        Map<String, Object> qrCode = DatabaseWrapper.queryFirst(
            "SELECT * FROM pix_qr_codes WHERE id = '" + qrCodeId + "'"
        );

        assertNotNull(qrCode, "QRCode deve existir no banco");
        assertEquals("PENDING", qrCode.get("status"), "Status deve ser PENDING");
        assertEquals(4000, qrCode.get("amount"), "Valor deve ser 4000");
    }

    @Test
    public void exemploValidarStatusAposPagamento() {
        // 💡 Valida se o status foi atualizado após pagamento
        String qrCodeId = "pix_charabc123456789";
        
        Map<String, Object> qrCode = DatabaseWrapper.queryFirst(
            "SELECT status FROM pix_qr_codes WHERE id = '" + qrCodeId + "'"
        );

        if (qrCode != null) {
            assertEquals("PAID", qrCode.get("status"), "Status deve ser PAID");
        }
    }

    @Test
    public void exemploContarRegistros() {
        // 💡 Conta quantos QRCodes existem por status
        Map<String, Object> resultadoPendentes = DatabaseWrapper.queryFirst(
            "SELECT COUNT(*) as total FROM pix_qr_codes WHERE status = 'PENDING'"
        );
        
        Map<String, Object> resultadoPagos = DatabaseWrapper.queryFirst(
            "SELECT COUNT(*) as total FROM pix_qr_codes WHERE status = 'PAID'"
        );

        if (resultadoPendentes != null && resultadoPagos != null) {
            Object countPendentes = resultadoPendentes.get("total");
            Object countPagos = resultadoPagos.get("total");
            System.out.println("Pendentes: " + countPendentes);
            System.out.println("Pagos: " + countPagos);
        }
    }

    @Test
    public void exemploBuscarTodosQRCodes() {
        // 💡 Busca todos os QRCodes
        List<Map<String, Object>> qrCodes = DatabaseWrapper.query(
            "SELECT * FROM pix_qr_codes ORDER BY created_at DESC"
        );

        assertNotNull(qrCodes);
        for (Map<String, Object> qrCode : qrCodes) {
            System.out.println("QRCode ID: " + qrCode.get("id") + 
                             " - Status: " + qrCode.get("status") + 
                             " - Amount: " + qrCode.get("amount"));
        }
    }

    @Test
    public void exemploBuscarQRCodesPorStatus() {
        // 💡 Busca QRCodes filtrados por status
        List<Map<String, Object>> qrCodesPendentes = DatabaseWrapper.query(
            "SELECT * FROM pix_qr_codes WHERE status = 'PENDING'"
        );

        assertNotNull(qrCodesPendentes);
        for (Map<String, Object> qrCode : qrCodesPendentes) {
            assertEquals("PENDING", qrCode.get("status"), "Status deve ser PENDING");
        }
    }

    @Test
    public void exemploValidarCamposEspecificos() {
        // 💡 Valida campos específicos após operação na API
        String qrCodeId = "pix_charabc123456789";
        
        Map<String, Object> qrCode = DatabaseWrapper.queryFirst(
            "SELECT id, status, amount, created_at FROM pix_qr_codes WHERE id = '" + qrCodeId + "'"
        );

        if (qrCode != null) {
            assertNotNull(qrCode.get("id"), "ID deve existir");
            assertNotNull(qrCode.get("status"), "Status deve existir");
            assertNotNull(qrCode.get("amount"), "Amount deve existir");
            assertNotNull(qrCode.get("created_at"), "Created_at deve existir");
        }
    }

    // ========== EXEMPLOS COM ARQUIVOS SQL ==========

    @Test
    public void exemploConsultaDeArquivoSQL() {
        // 💡 Executa query a partir de um arquivo SQL em src/test/resources/sqls/
        List<Map<String, Object>> usuarios = DatabaseWrapper.queryFromFile("buscar_usuario.sql");

        assertNotNull(usuarios);
        if (!usuarios.isEmpty()) {
            Map<String, Object> usuario = usuarios.get(0);
            System.out.println("Email: " + usuario.get("email"));
        }
    }

    @Test
    public void exemploQueryFirstDeArquivoSQL() {
        // 💡 Executa queryFirst a partir de um arquivo SQL
        Map<String, Object> qrCode = DatabaseWrapper.queryFirstFromFile("buscar_qrcode_por_id.sql");

        if (qrCode != null) {
            System.out.println("ID: " + qrCode.get("id"));
            System.out.println("Status: " + qrCode.get("status"));
        }
    }

    @Test
    public void exemploLerArquivoSQLManualmente() {
        // 💡 Lê o conteúdo do arquivo SQL e usa como string
        String sql = DatabaseWrapper.readSqlFile("buscar_qrcodes_pendentes.sql");
        
        List<Map<String, Object>> qrCodes = DatabaseWrapper.query(sql);
        
        assertNotNull(qrCodes);
        for (Map<String, Object> qrCode : qrCodes) {
            assertEquals("PENDING", qrCode.get("status"), "Status deve ser PENDING");
        }
    }

    @Test
    public void exemploArquivoSQLSemExtensao() {
        // 💡 Pode passar o nome sem .sql, será adicionado automaticamente
        List<Map<String, Object>> usuarios = DatabaseWrapper.queryFromFile("buscar_usuario");
        // Equivale a buscar_usuario.sql

        assertNotNull(usuarios);
    }
}
