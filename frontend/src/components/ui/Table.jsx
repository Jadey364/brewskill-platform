export default function Table({ caption, columns, rows, getRowKey = row => row.id, emptyMessage = 'No items to display.' }) {
  return <div className="table-region" role="region" aria-label={caption} tabIndex={0}>
    <table className="table"><caption className="sr-only">{caption}</caption><thead><tr>{columns.map(column => <th key={column.key} scope="col">{column.header}</th>)}</tr></thead>
      <tbody>{rows.map(row => <tr key={getRowKey(row)}>{columns.map(column => {
        const Cell = column.rowHeader ? 'th' : 'td'
        return <Cell key={column.key} scope={column.rowHeader ? 'row' : undefined}>{column.render ? column.render(row) : row[column.key]}</Cell>
      })}</tr>)}{rows.length === 0 && <tr><td colSpan={columns.length}>{emptyMessage}</td></tr>}</tbody>
    </table>
  </div>
}
