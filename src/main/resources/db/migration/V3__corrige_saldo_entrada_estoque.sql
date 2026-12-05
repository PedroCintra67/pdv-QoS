DROP TRIGGER IF EXISTS atualiza_produto_estoque_AFTER_INSERT;

DELIMITER $$

CREATE TRIGGER atualiza_produto_estoque_AFTER_INSERT
AFTER INSERT ON estoque_movimentacao
FOR EACH ROW
BEGIN
    IF NEW.tipo = 'ENTRADA' THEN
        UPDATE produto_estoque
        SET qtd = qtd + NEW.qtd
        WHERE produto_codigo = NEW.produto_codigo;
    ELSEIF NEW.tipo = 'SAIDA' THEN
        UPDATE produto_estoque
        SET qtd = qtd - NEW.qtd
        WHERE produto_codigo = NEW.produto_codigo AND qtd >= NEW.qtd;
    END IF;
END$$

DELIMITER ;
