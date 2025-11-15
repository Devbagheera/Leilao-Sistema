import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import javax.swing.JOptionPane;

public class ProdutosDAO {

    private ArrayList<ProdutosDTO> listagem = new ArrayList<>();

    public void cadastrarProduto(ProdutosDTO produto) {
        String sql = "INSERT INTO produtos (nome, valor, status) VALUES (?, ?, ?)";

        // try-with-resources fecha Connection e PreparedStatement automaticamente
        try (Connection conn = new conectaDAO().connectDB();
             PreparedStatement prep = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            prep.setString(1, produto.getNome());
            prep.setInt(2, produto.getValor());
            prep.setString(3, produto.getStatus());
            int affected = prep.executeUpdate();

            // se inseriu, tenta recuperar o id gerado
            if (affected > 0) {
                try (ResultSet keys = prep.getGeneratedKeys()) {
                    if (keys.next()) {
                        produto.setId(keys.getInt(1));
                    }
                }
            }

            // atualiza lista local — opcional, dependendo da sua lógica
            listagem.add(produto);
            JOptionPane.showMessageDialog(null, "Cadastro realizado com sucesso!");
        } catch (SQLException exception) {
            JOptionPane.showMessageDialog(null, "Um erro ocorreu no SQL: " + exception.getMessage());
            exception.printStackTrace();
        }
    }

    public void venderProduto(int id) {
        String sql = "UPDATE produtos SET status = 'Vendido' WHERE id = ?";

        try (Connection conn = new conectaDAO().connectDB();
             PreparedStatement prep = conn.prepareStatement(sql)) {

            prep.setInt(1, id);
            int updated = prep.executeUpdate();

            if (updated == 0) {
                JOptionPane.showMessageDialog(null, "Nenhum produto encontrado com o id informado.");
            }
        } catch (SQLException exception) {
            JOptionPane.showMessageDialog(null, "Um erro ocorreu no SQL: " + exception.getMessage());
            exception.printStackTrace();
        }
    }

    /**
     * Lista produtos. Se soldOnly for true, retorna apenas os com status = 'Vendido'.
     */
    public ArrayList<ProdutosDTO> listarProdutos(boolean soldOnly) {
        String where = soldOnly ? " WHERE status = 'Vendido'" : "";
        String sql = "SELECT id, nome, valor, status FROM produtos" + where;

        listagem.clear();

        try (Connection conn = new conectaDAO().connectDB();
             PreparedStatement prep = conn.prepareStatement(sql);
             ResultSet resultset = prep.executeQuery()) {

            while (resultset.next()) {
                ProdutosDTO product = new ProdutosDTO();
                product.setId(resultset.getInt("id"));
                product.setNome(resultset.getString("nome"));
                product.setValor(resultset.getInt("valor"));
                product.setStatus(resultset.getString("status"));

                listagem.add(product);
            }
        } catch (SQLException exception) {
            JOptionPane.showMessageDialog(null, "Um erro ocorreu no SQL: " + exception.getMessage());
            exception.printStackTrace();
        }

        return listagem;
    }

    /**
     * Sobrecarga que retorna todos os produtos (equivalente a soldOnly = false).
     */
    public ArrayList<ProdutosDTO> listarProdutos() {
        return listarProdutos(false);
    }
}