/**
 * 全局时间格式化函数 - 统一处理所有时间格式
 * @param {Date|string|number} date - 日期对象、时间戳或日期字符串
 * @param {string} format - 格式模板，默认 'YYYY-MM-DD HH:mm:ss'
 * @returns {string} 格式化后的时间字符串
 */
export function formatTime(date, format = 'YYYY-MM-DD HH:mm:ss') {
  if (!date) return ''
  let d
  if (date instanceof Date) {
    d = date
  } else if (typeof date === 'number') {
    d = new Date(date)
  } else {
    d = new Date(date)
  }
  if (isNaN(d.getTime())) return ''

  const pad = (n) => (n < 10 ? '0' + n : n)
  const map = {
    YYYY: d.getFullYear(),
    MM: pad(d.getMonth() + 1),
    DD: pad(d.getDate()),
    HH: pad(d.getHours()),
    mm: pad(d.getMinutes()),
    ss: pad(d.getSeconds())
  }
  return format.replace(/YYYY|MM|DD|HH|mm|ss/g, (m) => map[m])
}

/**
 * 格式化日期(仅日期部分)
 */
export function formatDate(date) {
  return formatTime(date, 'YYYY-MM-DD')
}
