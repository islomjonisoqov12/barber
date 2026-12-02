import { useEffect, useState } from 'react'
import { deletePortfolioPhoto, getMyPhotos, uploadPortfolioPhoto } from '../../../api/barbers'
import { fileUrl } from '../../../api/client'
import { useAsyncAction } from '../../../hooks/useAsyncAction'
import styles from '../../../styles/Form.module.css'
import { useMainButton } from '../../../telegram/useMainButton'
import type { PortfolioPhoto } from '../../../types'

const MIN_PHOTOS = 3
const MAX_PHOTOS = 6

export default function PhotosStep({ onFinish }: { onFinish: () => Promise<void> }) {
  const [photos, setPhotos] = useState<PortfolioPhoto[]>([])
  const [uploading, setUploading] = useState(false)
  const { run: finish, busy } = useAsyncAction(onFinish)

  useEffect(() => {
    getMyPhotos()
      .then(setPhotos)
      .catch(() => undefined)
  }, [])

  useMainButton('Tayyor', finish, photos.length >= MIN_PHOTOS && !uploading && !busy)

  const addPhotos = async (files: File[]) => {
    setUploading(true)
    try {
      for (const file of files.slice(0, MAX_PHOTOS - photos.length)) {
        const photo = await uploadPortfolioPhoto(file)
        setPhotos((list) => [...list, photo])
      }
    } catch {
      // shown by api/client
    } finally {
      setUploading(false)
    }
  }

  const remove = async (id: number) => {
    await deletePortfolioPhoto(id)
    setPhotos((list) => list.filter((p) => p.id !== id))
  }

  return (
    <>
      <h1 className={styles.title}>Ish namunalari</h1>
      <p className={styles.hint}>
        {MIN_PHOTOS}–{MAX_PHOTOS} ta rasm yuklang. Mijozlar ishingizni shu rasmlarga qarab tanlaydi.
      </p>
      <div className={styles.grid}>
        {photos.map((photo) => (
          <div key={photo.id} className={styles.thumb}>
            <img src={fileUrl(photo.url)} alt="" />
            <button type="button" className={styles.thumbRemove} onClick={() => remove(photo.id).catch(() => undefined)}>
              ✕
            </button>
          </div>
        ))}
        {photos.length < MAX_PHOTOS && (
          <label className={styles.addTile}>
            {uploading ? '…' : '+'}
            <input
              className={styles.hiddenInput}
              type="file"
              accept="image/jpeg,image/png,image/webp"
              multiple
              disabled={uploading}
              onChange={(e) => addPhotos(Array.from(e.target.files ?? []))}
            />
          </label>
        )}
      </div>
    </>
  )
}
