package com.ccb.slogan;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileOutputStream;
import java.io.IOException;

/**
 * 生成测试用的导入 Excel 文件：
 * 1. 数据项导入模板 (44列)
 * 2. 码值导入模板
 */
public class TestExcelGenerator {

    private static final String OUTPUT_DIR = "test-excel/";

    public static void main(String[] args) throws IOException {
        new java.io.File(OUTPUT_DIR).mkdirs();
        generateDataItemExcel();
        generateCodeValueExcel();
        System.out.println("Test Excel files generated in: " + OUTPUT_DIR);
    }

    /** 生成数据项导入 Excel (44列模板) */
    static void generateDataItemExcel() throws IOException {
        Workbook wb = new XSSFWorkbook();
        Sheet sheet = wb.createSheet("Sheet1");

        // 表头行
        String[] headers = {
            "数据项编号", "数据项分类", "信息大类", "信息小类", "英文简称", "中文名称",
            "英文名称", "业务目的", "业务定义", "业务规则", "数据来源", "维度",
            "加工点（计算区）", "源编号", "派生数据与企业级数据项映射",
            "数据类别", "数据格式", "有效域值", "引用代码", "域编号", "域中文名",
            "COBOL规范命名", "C规范命名", "JAVA规范命名",
            "COBOL数据格式", "C数据格式", "JAVA数据格式",
            "ORACLE数据格式", "DB2数据格式", "INFORMIX数据库格式",
            "TERADATA数据库格式", "Greenplum/PostgreSQL",
            "MYSQL数据格式", "HIVE数据格式",
            "报文数据类型 (XML)", "报文数据长度 (XML)",
            "报文数据类型 (CICS)", "报文数据长度 (CICS)",
            "注册方", "开发中心", "注册时间", "数据项状态",
            "计划生产生效期次", "计划生产生效日期", "备注"
        };

        Row headerRow = sheet.createRow(0);
        CellStyle headerStyle = wb.createCellStyle();
        Font headerFont = wb.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);
        headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // 测试数据行 — 覆盖各种场景
        Object[][] data = {
            // {itemCode, category, major, minor, enShort, cnName, enName, bizPurpose, bizDef, bizRule, src, dim, calc, origin, derived,
            //  dataCategory, dataFormat, domainValue, refCode, domainId, domainCN,
            //  cobolName, cName, javaName, cobolFmt, cFmt, javaFmt,
            //  oracleFmt, db2Fmt, informixFmt, teradataFmt, gpFmt,
            //  mysqlFmt, hiveFmt, xmlType, xmlLen, cicsType, cicsLen,
            //  registrant, devCenter, regTime, status, batch, effDate, remark}

            // --- 客户信息类 ---
            {"100001", "业务数据", "客户信息", "基本信息", "Cst_ID", "客户编号", "Customer ID",
             "唯一标识客户", "用于在各系统中唯一标识一位客户", "不超过18位", "核心系统", "",
             "", "", "", "编码类", "18|n", "[0,999999999999999999]", "客户编号", "10001", "客户编号域",
             "CST-ID", "cst_id", "cstId", "PIC X(18)", "char var[19]", "String",
             "CHAR(18)", "", "", "", "",
             "CHAR(18)", "", "C", "18", "", "",
             "数据治理部", "数据平台", "2026-01-15 10:00:00", "Y", "", "", "主键字段"},

            {"100002", "业务数据", "客户信息", "基本信息", "Cst_Nm", "客户姓名", "Customer Name",
             "客户法定姓名", "个人客户的法定姓名", "", "核心系统", "",
             "", "", "", "文本类", "180|n", "", "", "", "",
             "CST-NM", "cst_nm", "cstNm", "PIC X(180)", "char var[181]", "String",
             "VARCHAR2(180)", "", "", "", "",
             "VARCHAR(180)", "", "C", "180", "", "",
             "数据治理部", "数据平台", "2026-01-15 10:00:00", "Y", "", "", ""},

            {"100003", "业务数据", "客户信息", "基本信息", "Idv_Lgl_Mn", "个人法定名称", "Individual Legal Name",
             "个人法定名称", "", "", "核心系统", "",
             "", "", "", "文本类", "80|n", "", "", "", "",
             "", "", "", "", "", "",
             "VARCHAR2(80)", "", "", "", "",
             "VARCHAR(80)", "", "C", "80", "", "",
             "数据治理部", "数据平台", "2026-01-15 10:00:00", "Y", "", "", ""},

            // --- 账户信息类 ---
            {"200001", "业务数据", "账户信息", "账户明细", "Acct_No", "账号", "Account Number",
             "银行账号", "", "", "核心系统", "",
             "", "", "", "编码类", "20|n", "", "账号", "20001", "账号域",
             "", "", "", "", "", "",
             "CHAR(20)", "", "", "", "",
             "CHAR(20)", "", "C", "20", "", "",
             "数据治理部", "数据平台", "2026-01-15 10:00:00", "Y", "", "", ""},

            {"200002", "业务数据", "账户信息", "账户明细", "Acct_Bal", "账户余额", "Account Balance",
             "账户当前余额", "", "", "核心系统", "",
             "", "", "", "数值类", "18,2|n", "[0,9999999999999999.99]", "", "", "",
             "", "", "", "", "", "",
             "NUMBER(18,2)", "", "", "", "",
             "DECIMAL(18,2)", "", "N", "18", "", "",
             "数据治理部", "数据平台", "2026-01-15 10:00:00", "Y", "", "", ""},

            // --- 交易信息类 ---
            {"300001", "业务数据", "交易信息", "交易流水", "Txn_Amt", "交易金额", "Transaction Amount",
             "交易发生金额", "", "", "交易系统", "",
             "", "", "", "数值类", "18,2|n", "", "", "", "",
             "", "", "", "", "", "",
             "NUMBER(18,2)", "", "", "", "",
             "DECIMAL(18,2)", "", "N", "18", "", "",
             "数据治理部", "交易平台", "2026-01-20 09:00:00", "Y", "", "", ""},

            {"300002", "业务数据", "交易信息", "交易流水", "Txn_Dt", "交易日期", "Transaction Date",
             "交易发生日期", "", "", "交易系统", "",
             "", "", "", "日期类", "8|n", "", "", "", "",
             "", "", "", "", "", "",
             "DATE", "", "", "", "",
             "DATE", "", "D", "8", "", "",
             "数据治理部", "交易平台", "2026-01-20 09:00:00", "Y", "", "", ""},

            {"300003", "业务数据", "交易信息", "交易流水", "Txn_Insid", "交易机构编号", "Transaction Institution ID",
             "发起交易的机构编号", "", "", "交易系统", "",
             "", "", "", "编码类", "9|n", "", "机构", "30001", "交易机构域",
             "", "", "", "", "", "",
             "CHAR(9)", "", "", "", "",
             "CHAR(9)", "", "C", "9", "", "",
             "数据治理部", "交易平台", "2026-01-20 09:00:00", "Y", "", "", ""},

            // --- 停用状态数据（用于测试停用标记）---
            {"900001", "业务数据", "已停用类", "废弃", "Old_Field", "已停用字段", "Deprecated Field",
             "已不再使用的旧字段", "", "", "遗留系统", "",
             "", "", "", "文本类", "50|n", "", "", "", "",
             "", "", "", "", "", "",
             "VARCHAR2(50)", "", "", "", "",
             "VARCHAR(50)", "", "C", "50", "", "",
             "数据治理部", "遗留系统", "2020-06-01 08:00:00", "N", "", "", "此字段已废弃不再使用"},
        };

        for (int r = 0; r < data.length; r++) {
            Row row = sheet.createRow(r + 1);
            Object[] rowData = data[r];
            for (int c = 0; c < rowData.length; c++) {
                Cell cell = row.createCell(c);
                Object val = rowData[c];
                if (val instanceof Number) {
                    cell.setCellValue(((Number) val).doubleValue());
                } else {
                    cell.setCellValue(val != null ? val.toString() : "");
                }
            }
        }

        // 自动调整列宽
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }

        try (FileOutputStream fos = new FileOutputStream(OUTPUT_DIR + "数据项导入测试.xlsx")) {
            wb.write(fos);
        }
        wb.close();
        System.out.println("  Generated: 数据项导入测试.xlsx (" + data.length + " rows)");
    }

    /** 生成码值导入 Excel */
    static void generateCodeValueExcel() throws IOException {
        Workbook wb = new XSSFWorkbook();
        Sheet sheet = wb.createSheet("Sheet1");

        String[] headers = {
            "域编号", "域中文名称", "代码取值", "代码中文名称",
            "代码英文简称", "代码英文翻译", "繁体中文",
            "COBOL命名", "C命名", "JAVA命名", "定义", "备注"
        };

        Row headerRow = sheet.createRow(0);
        CellStyle headerStyle = wb.createCellStyle();
        Font headerFont = wb.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);
        headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // 测试码值数据
        Object[][] data = {
            // 客户编号域
            {"10001", "客户编号域", "001", "个人客户", "IND", "Individual Customer", "", "", "", "", "个人客户类型", ""},
            {"10001", "客户编号域", "002", "企业客户", "CORP", "Corporate Customer", "", "", "", "", "企业客户类型", ""},
            {"10001", "客户编号域", "003", "机构客户", "INST", "Institutional Customer", "", "", "", "", "机构客户类型", ""},

            // 交易机构域
            {"30001", "交易机构域", "001", "总行营业部", "HQ", "Headquarters", "", "", "", "", "", ""},
            {"30001", "交易机构域", "002", "北京分行", "BJ", "Beijing Branch", "", "", "", "", "", ""},
            {"30001", "交易机构域", "003", "上海分行", "SH", "Shanghai Branch", "", "", "", "", "", ""},
            {"30001", "交易机构域", "004", "深圳分行", "SZ", "Shenzhen Branch", "", "", "", "", "", ""},

            // 性别域
            {"40001", "性别域", "M", "男", "M", "Male", "", "", "", "", "男性", ""},
            {"40001", "性别域", "F", "女", "F", "Female", "", "", "", "", "女性", ""},
            {"40001", "性别域", "U", "未知", "U", "Unknown", "", "", "", "", "未提供性别信息", ""},

            // 证件类型域
            {"50001", "证件类型域", "01", "居民身份证", "ID", "Identity Card", "", "", "", "", "中国大陆居民身份证", ""},
            {"50001", "证件类型域", "02", "护照", "PASSPORT", "Passport", "", "", "", "", "", ""},
            {"50001", "证件类型域", "03", "军官证", "MILITARY", "Military ID", "", "", "", "", "", ""},
            {"50001", "证件类型域", "04", "港澳通行证", "HKMA", "HK-Macau Permit", "", "", "", "", "", ""},
        };

        for (int r = 0; r < data.length; r++) {
            Row row = sheet.createRow(r + 1);
            Object[] rowData = data[r];
            for (int c = 0; c < rowData.length; c++) {
                Cell cell = row.createCell(c);
                Object val = rowData[c];
                cell.setCellValue(val != null ? val.toString() : "");
            }
        }

        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }

        try (FileOutputStream fos = new FileOutputStream(OUTPUT_DIR + "码值导入测试.xlsx")) {
            wb.write(fos);
        }
        wb.close();
        System.out.println("  Generated: 码值导入测试.xlsx (" + data.length + " rows)");
    }
}
