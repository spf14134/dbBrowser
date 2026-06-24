import dayjs from 'dayjs';

export function formatDate(date) {
  if (!date) return '-';
  return dayjs(date).format('YYYY-MM-DD HH:mm:ss');
}

export function formatFileSize(bytes) {
  if (bytes === 0) return '0 B';
  const k = 1024;
  const sizes = ['B', 'KB', 'MB', 'GB'];
  const i = Math.floor(Math.log(bytes) / Math.log(k));
  return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
}

export function buildJdbcUrl(dbType, host, port, database) {
  switch (dbType) {
    case 'MYSQL':
      return `jdbc:mysql://${host}:${port}/${database}?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai`;
    case 'POSTGRESQL':
      return `jdbc:postgresql://${host}:${port}/${database}`;
    case 'ORACLE':
      return `jdbc:oracle:thin:@${host}:${port}:${database}`;
    case 'SQLSERVER':
      return `jdbc:sqlserver://${host}:${port};databaseName=${database}`;
    case 'DAMENG':
      return `jdbc:dm://${host}:${port}/${database}`;
    default:
      return '';
  }
}
