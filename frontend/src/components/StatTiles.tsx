import styles from '../styles/Stats.module.css'

export default function StatTiles({ tiles }: { tiles: { label: string; value: string | number }[] }) {
  return (
    <div className={styles.tiles}>
      {tiles.map((tile) => (
        <div key={tile.label} className={styles.tile}>
          <span className={styles.tileValue}>{tile.value}</span>
          <span className={styles.tileLabel}>{tile.label}</span>
        </div>
      ))}
    </div>
  )
}
