import formStyles from '../../../styles/Form.module.css'
import mapStyles from '../../../styles/MapPage.module.css'
import type { BookingType } from '../../../types'
import { formatPrice } from '../../../utils/format'

interface Props {
  type: BookingType
  extraPrice: number
  address: string
  onTypeChange: (type: BookingType) => void
  onAddressChange: (address: string) => void
}

export default function PlacePicker({ type, extraPrice, address, onTypeChange, onAddressChange }: Props) {
  return (
    <>
      <div className={mapStyles.tabs}>
        <button
          type="button"
          className={type === 'IN_SHOP' ? mapStyles.tabActive : mapStyles.tab}
          onClick={() => onTypeChange('IN_SHOP')}
        >
          Borib oldirish
        </button>
        <button
          type="button"
          className={type === 'HOME' ? mapStyles.tabActive : mapStyles.tab}
          onClick={() => onTypeChange('HOME')}
        >
          Uyga chaqirish (+{formatPrice(extraPrice)})
        </button>
      </div>
      {type === 'HOME' && (
        <input
          className={formStyles.input}
          placeholder="Uy manzili (ko'cha, uy, xonadon)"
          maxLength={255}
          value={address}
          onChange={(e) => onAddressChange(e.target.value)}
        />
      )}
    </>
  )
}
