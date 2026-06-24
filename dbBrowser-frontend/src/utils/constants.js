export const API_BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080/api';
export const AES_KEY = import.meta.env.VITE_AES_KEY || '';
export const AES_IV = import.meta.env.VITE_AES_IV || '';

export const DB_TYPES = {
  MYSQL: { label: 'MySQL', driverClass: 'com.mysql.cj.jdbc.Driver', port: 3306, urlPrefix: 'jdbc:mysql://' },
  POSTGRESQL: { label: 'PostgreSQL', driverClass: 'org.postgresql.Driver', port: 5432, urlPrefix: 'jdbc:postgresql://' },
  ORACLE: { label: 'Oracle', driverClass: 'oracle.jdbc.OracleDriver', port: 1521, urlPrefix: 'jdbc:oracle:thin:@' },
  SQLSERVER: { label: 'SQL Server', driverClass: 'com.microsoft.sqlserver.jdbc.SQLServerDriver', port: 1433, urlPrefix: 'jdbc:sqlserver://' },
  DAMENG: { label: '达梦', driverClass: 'dm.jdbc.driver.DmDriver', port: 5236, urlPrefix: 'jdbc:dm://' },
};
