-- 仓库表，存放仓库基本信息
CREATE TABLE bb_warehouse(
                             id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
                             warehouse_code VARCHAR(50) NOT NULL UNIQUE COMMENT '仓库编码',
                             warehouse_name VARCHAR(100) NOT NULL COMMENT '仓库名称',
                             location VARCHAR(255) DEFAULT NULL COMMENT '仓库位置描述',
                             mannager VARCHAR(50) DEFAULT NULL COMMENT '负责人',
                             status TINYINT DEFAULT 1 COMMENT '状态(1：启用，0：停用)',
                             created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                             updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='仓库信息表';

-- 商品表，商品基本信息
CREATE TABLE bb_product(
                           id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
                           product_code VARCHAR(50) NOT NULL UNIQUE COMMENT '商品编码',
                           product_name VARCHAR(100) NOT NULL COMMENT '商品名称',
                           spec VARCHAR(100) DEFAULT NULL COMMENT '规格型号',
                           unit VARCHAR(20) DEFAULT '件' COMMENT '计量单位',
                           category VARCHAR(50) DEFAULT NULL COMMENT '分类',
                           status TINYINT DEFAULT 1 COMMENT '状态(1：启用，0：停用)',
                           created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                           updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品信息表';

-- 销售表
CREATE TABLE bb_sales_record(
                                id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
                                warehouse_id BIGINT NOT NULL COMMENT '仓库ID',
                                product_id BIGINT NOT NULL COMMENT '商品ID',
                                sale_date DATE NOT NULL COMMENT '销售日期',
                                product_name VARCHAR(100) NOT NULL COMMENT '商品名称',
                                quantity DECIMAL(18,2) NOT NULL COMMENT '销售数量',
                                revenue DECIMAL(18,2) DEFAULT 0 COMMENT '销售金额',
                                category VARCHAR(50) DEFAULT NULL COMMENT '分类',
                                created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品销售记录表';


-- 库存表
CREATE TABLE bb_inventory(
                             id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
                             warehouse_id BIGINT NOT NULL COMMENT '仓库ID',
                             product_id BIGINT NOT NULL COMMENT '商品ID',
                             quantity DECIMAL(18,2) DEFAULT 0 COMMENT '当前库存量',
                             locked_quantity DECIMAL(18,2) DEFAULT 0 COMMENT '锁定库存量(如调拨中未完成的部分)',
                             updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                             UNIQUE KEY uk_inventory_wh_prod(warehouse_id,product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存表';


-- 调拨单主表
CREATE TABLE bb_transfer_order(
                                  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
                                  order_no VARCHAR(50) NOT NULL UNIQUE COMMENT '调拨单号',
                                  source_warehouse_id BIGINT NOT NULL COMMENT '调出仓库ID',
                                  target_warehouse_id BIGINT NOT NULL COMMENT '调入仓库ID',
                                  product_id BIGINT NOT NULL COMMENT '商品ID',
                                  status TINYINT DEFAULT 0 COMMENT '状态(0：待审核，1：已审核，2：调拨中，3：已完成，4：已取出)',
                                  transfer_type int DEFAULT 0 COMMENT '调拨类型：1智能，0人工',
                                  transfer_date DATE DEFAULT NULL COMMENT '调拨日期',
                                  comment text COMMENT '说明',
                                  created_by VARCHAR(50) DEFAULT NULL COMMENT '创建人',
                                  approved_by VARCHAR(50) DEFAULT NULL COMMENT '审核人',
                                  created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                  updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                  UNIQUE KEY uk_inventory_wh_prod(warehouse_id,product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='调拨单主表';