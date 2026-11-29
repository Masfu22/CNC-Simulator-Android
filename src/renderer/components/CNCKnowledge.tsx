import { useMemo, useState } from 'react'
import { Dialog } from './Dialog'

type Topic = 'tools' | 'symbols' | 'codes' | 'drawing'
type Entry = { title: string; meaning: string; example?: string; note?: string }

const catalog: Record<Topic, Entry[]> = {
  tools: [
    { title: 'CNMG', meaning: 'Insert berbentuk belah ketupat 80°. Umumnya kuat untuk pembubutan kasar dan semi-finishing.', note: 'Cocok untuk pemotongan stabil; pilih grade dan chipbreaker sesuai material.' },
    { title: 'DNMG', meaning: 'Insert berbentuk belah ketupat 55°. Dapat menjangkau kontur dan sudut yang lebih tajam dibanding CNMG.' },
    { title: 'VNMG', meaning: 'Insert berbentuk belah ketupat 35°. Berguna untuk kontur tajam dan finishing, tetapi ujungnya lebih rapuh.' },
    { title: 'TNMG', meaning: 'Insert segitiga 60°. Memiliki beberapa sisi potong dan sering dipakai untuk roughing.' },
    { title: 'Pahat ulir', meaning: 'Pahat dengan profil sesuai standar ulir, misalnya 60° untuk ulir metrik ISO.' , note: 'Sudut, pitch, dan profil pahat harus sesuai jenis ulir.' },
    { title: 'Pahat alur / parting', meaning: 'Pahat sempit untuk membuat alur atau memotong benda kerja.' },
    { title: 'Boring bar', meaning: 'Pahat batang untuk memperbesar atau merapikan diameter bagian dalam lubang.' }
  ],
  symbols: [
    { title: 'Ø', meaning: 'Diameter. Contoh Ø20 berarti diameter 20 mm jika satuan gambar mm.' },
    { title: 'R', meaning: 'Radius atau jari-jari. R5 berarti radius 5 mm.' },
    { title: '±', meaning: 'Toleransi dua arah. 20 ±0,1 berarti ukuran dapat berada pada 19,9 sampai 20,1.' },
    { title: '⌵ / chamfer', meaning: 'Sering menunjukkan sisi serong; nilai chamfer dan sudut harus dibaca dari notasi gambar.' },
    { title: 'Ra', meaning: 'Parameter kekasaran permukaan. Nilai lebih kecil biasanya berarti permukaan lebih halus.' },
    { title: 'Datum / referensi', meaning: 'Titik atau bidang acuan untuk pengukuran dan penentuan koordinat.' }
  ],
  codes: [
    { title: 'G00', meaning: 'Gerak cepat menuju posisi. Tidak digunakan untuk pemakanan pemotongan.', example: 'G00 X32 Z2' },
    { title: 'G01', meaning: 'Gerak lurus dengan pemakanan.', example: 'G01 X20 Z-40 F0.15' },
    { title: 'G02 / G03', meaning: 'Gerak interpolasi busur searah / berlawanan arah jarum jam pada bidang aktif. Makna arah tergantung bidang dan controller.' },
    { title: 'G96 / G97', meaning: 'G96: kecepatan potong konstan. G97: putaran spindle konstan.' },
    { title: 'G90 / G91', meaning: 'Umumnya memilih koordinat absolut / inkremental pada banyak kontrol; pastikan fungsi sesuai controller yang digunakan.' },
    { title: 'M03 / M04 / M05', meaning: 'Spindle berputar searah / berlawanan arah / berhenti.' },
    { title: 'M08 / M09', meaning: 'Coolant hidup / mati pada konfigurasi umum.' },
    { title: 'M30', meaning: 'Akhir program dan reset pada banyak controller.' }
  ],
  drawing: [
    { title: 'Mulai dari datum', meaning: 'Tentukan titik nol benda kerja, biasanya muka benda Z0 dan sumbu tengah X0 pada bubut, sesuai setup mesin.' },
    { title: 'Baca diameter dan panjang', meaning: 'Catat diameter awal, diameter akhir, panjang tiap step, serta posisi bahu.' },
    { title: 'Periksa toleransi', meaning: 'Tentukan ukuran nominal dan batas atas/bawah sebelum memilih pahat dan parameter.' },
    { title: 'Identifikasi bentuk', meaning: 'Pisahkan kontur menjadi operasi: facing, straight turning, taper, groove, thread, drilling, dan chamfer.' },
    { title: 'Konfirmasi hasil OCR', meaning: 'Pembacaan foto oleh AI dapat salah. Selalu cocokkan ukuran, simbol, dan toleransi dengan gambar asli sebelum membuat program.' }
  ]
}

const labels: Record<Topic, string> = { tools: 'Jenis pahat', symbols: 'Simbol', codes: 'Kode G/M', drawing: 'Baca gambar' }

export function CNCKnowledge({ onClose }: { onClose: () => void }) {
  const [topic, setTopic] = useState<Topic>('tools')
  const [query, setQuery] = useState('')
  const entries = useMemo(() => catalog[topic].filter((entry) =>
    (entry.title + ' ' + entry.meaning + ' ' + (entry.example ?? '') + ' ' + (entry.note ?? '')).toLowerCase().includes(query.trim().toLowerCase())
  ), [topic, query])
  return (
    <Dialog title="Pusat Pengetahuan CNC" className="cnc-knowledge" onClose={onClose} closeOnBackdrop footer={<button className="btn primary" onClick={onClose}>Tutup</button>}>
      <div className="knowledge-tabs" role="tablist">
        {(Object.keys(labels) as Topic[]).map((key) => <button key={key} role="tab" aria-selected={topic === key} className={topic === key ? 'on' : ''} onClick={() => setTopic(key)}>{labels[key]}</button>)}
      </div>
      <label className="knowledge-search">Cari pengetahuan
        <input value={query} onChange={(e) => setQuery(e.target.value)} placeholder="Contoh: CNMG, G01, diameter…" />
      </label>
      <div className="knowledge-list">
        {entries.map((entry) => <article className="knowledge-card" key={entry.title}>
          <h3>{entry.title}</h3><p>{entry.meaning}</p>
          {entry.example && <code>{entry.example}</code>}
          {entry.note && <p className="muted">{entry.note}</p>}
        </article>)}
        {!entries.length && <p className="muted">Tidak ada materi yang cocok dengan pencarian.</p>}
      </div>
      <p className="knowledge-disclaimer">Materi untuk pembelajaran. Kode, mode, dan simbol dapat berbeda menurut controller serta konfigurasi mesin. Verifikasi manual sebelum menjalankan program.</p>
    </Dialog>
  )
}
