import { fileUrl } from '../../../api/client'
import styles from '../../../styles/Profile.module.css'
import type { PortfolioPhoto } from '../../../types'

export default function GallerySection({ photos }: { photos: PortfolioPhoto[] }) {
  if (photos.length === 0) return null
  return (
    <section className={styles.section}>
      <h2 className={styles.sectionTitle}>Ish namunalari</h2>
      <div className={styles.gallery}>
        {photos.map((photo) => (
          <img key={photo.id} src={fileUrl(photo.url)} alt="" loading="lazy" />
        ))}
      </div>
    </section>
  )
}
