package com.by.ai.transfer.dao;

/**
 * @author zhouboyang
 * @description:
 * @date 2026/4/28 21:01
 */

import com.by.ai.transfer.domain.vo.InventoryOrderVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 库存订单数据访问层
 */
@Mapper
public interface InventoryOrderDao {

    /**
     * 根据产品ID汇总库存订单数据
     *
     * @param productId 产品ID
     * @return 库存订单汇总列表
     */
    @Select("""
            SELECT 
                p.id AS productId,
                p.product_code,
                p.product_name,
                YEAR(o.transfer_date) AS year,
                QUARTER(o.transfer_date) AS quarter,
                SUM(i.transfer_quantity) AS totalTransferQty,
                o.source_warehouse_id,
                w.warehouse_code AS sourceWarehouseCode,
                w.warehouse_name AS sourceWarehouseName,
                o.target_warehouse_id,
                ww.warehouse_code AS targetWarehouseCode,
                ww.warehouse_name AS targetWarehouseName
            FROM bb_transfer_order o
            JOIN bb_transfer_order_item i ON o.id = i.transfer_order_id
            JOIN bb_product p ON i.product_id = p.id
            JOIN bb_warehouse w ON o.source_warehouse_id = w.id
            JOIN bb_warehouse ww ON o.target_warehouse_id = ww.id
            WHERE p.id = #{productId} and o.status = 3
            GROUP BY p.id, YEAR(o.transfer_date), QUARTER(o.transfer_date),w.id,ww.id
            """)
    List<InventoryOrderVo> collectInventoryOrderDataByProductId(@Param("productId") Integer productId);
}
