import { useEffect, useState } from 'react'

const paths = {
  home: 'M3 10 12 3l9 7v10H3z M9 20v-6h6v6',
  calendar: 'M4 5h16v16H4z M4 10h16 M8 3v4 M16 3v4 M8 14h2 M14 14h2 M8 17h2',
  quran: 'M12 6.253v13m0-13C10.832 5.477 9.246 5 7.5 5S4.168 5.477 3 6.253v13C4.168 18.477 5.754 18 7.5 18s3.332.477 4.5 1.253m0-13C13.168 5.477 14.754 5 16.5 5c1.747 0 3.332.477 4.5 1.253v13C19.832 18.477 18.247 18 16.5 18c-1.746 0-3.332.477-4.5 1.253',
  fasting: 'M12 3a9 9 0 1 0 9 9c0-.46-.04-.92-.1-1.36a5.38 5.38 0 0 1-6.54-6.54A8.95 8.95 0 0 0 12 3Z',
  imsakiyah: 'M19 21V5a2 2 0 0 0-2-2H7a2 2 0 0 0-2 2v16m14 0h2m-2 0h-5m-9 0H3m2 0h5m0 0v-5a1 1 0 0 1 1-1h2a1 1 0 0 1 1 1v5m-4 0h4',
  compass: 'M12 22a10 10 0 1 0 0-20 10 10 0 0 0 0 20Z M16 8l-2 6-6 2 2-6z',
  tasbeeh: 'M12 2a10 10 0 1 0 10 10A10 10 0 0 0 12 2Zm0 4a6 6 0 1 1-6 6 6 6 0 0 1 6-6Z',
  book: 'M12 6C8 3 4 4 2 5v14c4-2 7-1 10 1 3-2 6-3 10-1V5c-2-1-6-2-10 1v14',
  pin: 'M20 10c0 6-8 11-8 11s-8-5-8-11a8 8 0 1 1 16 0Z M12 13a3 3 0 1 0 0-6 3 3 0 0 0 0 6Z',
  settings: 'M4 6h16M4 12h16M4 18h16 M8 4v4 M15 10v4 M10 16v4',
  sun: 'M12 16a4 4 0 1 0 0-8 4 4 0 0 0 0 8Z M12 2v2 M12 20v2 M2 12h2 M20 12h2 M5 5l1 1 M18 18l1 1 M19 5l-1 1 M6 18l-1 1',
  rise: 'M3 18h18 M5 21h14 M7 15a5 5 0 0 1 10 0 M12 3v3 M5 7l2 2 M19 7l-2 2',
  moon: 'M20 15a8.5 8.5 0 0 1-11-11 8.5 8.5 0 1 0 11 11Z M17 4v4 M15 6h4',
  arrow: 'M6 9l6 6 6-6',
  menu: 'M4 6h16M4 12h16M4 18h16'
}
type IconName = keyof typeof paths
function Icon({ name, size = 20 }: { name: IconName; size?: number }) {
  return <svg aria-hidden="true" width={size} height={size} viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.65" strokeLinecap="round" strokeLinejoin="round"><path d={paths[name]}/></svg>
}

const prayers = ['Imsak', 'Subuh', 'Syuruq', 'Dzuhur', 'Ashar', 'Maghrib', 'Isya']
const icons: IconName[] = ['moon', 'rise', 'rise', 'sun', 'sun', 'rise', 'moon']
const cities = [
  { name: 'Jakarta', zone: 'Asia/Jakarta', times: ['04:24','04:34','05:48','12:01','15:22','18:07','19:19'] },
  { name: 'Bandung', zone: 'Asia/Jakarta', times: ['04:19','04:29','05:44','11:57','15:17','18:02','19:14'] },
  { name: 'Makassar', zone: 'Asia/Makassar', times: ['04:32','04:42','05:55','12:01','15:19','18:08','19:20'] },
]
const tabs = [
  {label:'Home',icon:'home'},
  {label:'Kalender',icon:'calendar'},
  {label:'Kiblat',icon:'compass'},
  {label:"Qur'an",icon:'quran'},
  {label:'Puasa',icon:'fasting'},
  {label:'Imsakiyah',icon:'imsakiyah'},
  {label:'Tasbih',icon:'tasbeeh'},
  {label:'Doa',icon:'book'}
] as const

const dzikirList = [
  { name: 'Subhanallah', arabic: 'سُبْحَانَ اللَّهِ', target: 33 },
  { name: 'Alhamdulillah', arabic: 'الْحَمْدُ لِلَّهِ', target: 33 },
  { name: 'Allahu Akbar', arabic: 'اللَّهُ أَكْبَرُ', target: 33 },
  { name: 'Astaghfirullah', arabic: 'أَسْتَغْفِرُ اللَّهَ', target: 100 },
]

const sampleSurahs = [
  { nomor: 1, latin: 'Al-Fatihah', arabic: 'الفاتحة', arti: 'Pembukaan', ayat: 7, tempat: 'Mekah' },
  { nomor: 18, latin: 'Al-Kahf', arabic: 'الكهف', arti: 'Gua', ayat: 110, tempat: 'Mekah' },
  { nomor: 36, latin: 'Yasin', arabic: 'يس', arti: 'Ya Sin', ayat: 83, tempat: 'Mekah' },
  { nomor: 67, latin: 'Al-Mulk', arabic: 'الملك', arti: 'Kerajaan', ayat: 30, tempat: 'Mekah' },
  { nomor: 114, latin: 'An-Nas', arabic: 'الناس', arti: 'Manusia', ayat: 6, tempat: 'Mekah' },
]

const format = (n: number) => String(n).padStart(2, '0')
const toSec = (t: string) => { const [h,m] = t.split(':').map(Number); return h * 3600 + m * 60 }

function Mosque() {
  return <svg aria-hidden="true" viewBox="0 0 430 295" preserveAspectRatio="xMaxYMid slice" className="pointer-events-none absolute inset-y-0 right-0 h-full w-[58%]">
    <defs>
      <pattern id="lattice" width="34" height="34" patternUnits="userSpaceOnUse"><path d="M17 0 34 17 17 34 0 17Z" fill="none" stroke="#a6be9e" strokeOpacity=".13"/></pattern>
      <linearGradient id="fade"><stop stopColor="#123e33"/><stop offset=".34" stopColor="#123e33" stopOpacity="0"/></linearGradient>
    </defs>
    <path d="M1 0h429v295H1z" fill="url(#lattice)"/>
    <circle cx="290" cy="126" r="100" fill="#235345" opacity=".74"/>
    <circle cx="290" cy="126" r="110" fill="none" stroke="#6d8c75" strokeOpacity=".48"/>
    <path d="M304 48a22 22 0 1 0 25 26 20 20 0 0 1-25-26Z" fill="#ead098"/>
    <g fill="#ead098"><path d="M347 52v14m-7-7h14M242 79v11m-5-5h10" stroke="#ead098"/><circle cx="223" cy="108" r="2"/><circle cx="370" cy="91" r="2"/></g>
    <path d="M137 295v-71h42v-68h-5l17-27 17 27h-5v56h29v-25c0-30 31-45 58-67 27 22 58 37 58 67v25h30v-56h-5l17-27 17 27h-5v139Z" fill="#71947a"/>
    <path d="M142 295v-61h89v-39h117v39h57v61Z" fill="#4f7a65"/>
    <path d="M271 295v-47q0-16 18-25 18 9 18 25v47Zm-102 0v-37q0-9 14-16 14 7 14 16v37Zm163 0v-30q0-12 13-19 13 7 13 19v30Z" fill="#214e40"/>
    <path d="M0 0h430v295H0z" fill="url(#fade)"/>
  </svg>
}

export default function App() {
  const [cityIndex, setCity] = useState(0)
  const [activeTab, setTab] = useState('Home')
  const [sidebarOpen, setSidebarOpen] = useState(false)
  const [dark, setDark] = useState(false)
  const [settings, setSettings] = useState(false)
  const [calMode, setCalMode] = useState<'monthly' | 'weekly'>('monthly')
  const [selectedDay, setSelectedDay] = useState(22)
  const [selectedSurah, setSelectedSurah] = useState<typeof sampleSurahs[0] | null>(null)
  const [dzikirIdx, setDzikirIdx] = useState(0)
  const [count, setCount] = useState(0)
  const [preAlarm, setPreAlarm] = useState(10)
  const [audioAzan, setAudioAzan] = useState(true)
  const [now, setNow] = useState(() => new Date())

  useEffect(() => { const timer = window.setInterval(() => setNow(new Date()), 1000); return () => window.clearInterval(timer) }, [])
  const city = cities[cityIndex]
  const parts = new Intl.DateTimeFormat('en-GB', { timeZone: city.zone, hour: '2-digit', minute: '2-digit', second: '2-digit', hourCycle: 'h23' }).format(now).split(':').map(Number)
  const sec = parts[0] * 3600 + parts[1] * 60 + parts[2]
  const next = city.times.findIndex((t, i) => i !== 0 && i !== 2 && toSec(t) > sec)
  const nextIndex = next === -1 ? 1 : next
  const remaining = toSec(city.times[nextIndex]) - sec + (next < 0 ? 86400 : 0)
  const current = city.times.reduce((a,t,i) => toSec(t) <= sec ? i : a, 6)
  const date = new Intl.DateTimeFormat('id-ID', { dateStyle: 'full', timeZone: city.zone }).format(now)
  const hijri = new Intl.DateTimeFormat('id-ID-u-ca-islamic', { day:'numeric', month:'long', year:'numeric', timeZone:city.zone }).format(now)

  const activeDzikir = dzikirList[dzikirIdx]

  const monthDays = Array.from({ length: 31 }, (_, i) => i + 1)
  const firstDayOffset = 1
  const holidays: Record<number, string> = {
    25: 'Hari Raya Natal',
    31: 'Malam Tahun Baru'
  }

  const primaryTabs = tabs.slice(0, 3)

  return <div className={`min-h-screen ${dark ? 'bg-[#101f19] text-[#ebf6ef]' : 'bg-[#f5f5ee] text-[#19362b]'}`}>
    <header className={`border-b ${dark ? 'border-[#30493d] bg-[#172b22]' : 'border-[#dfe5d9] bg-[#fffef8]'}`}>
      <div className="mx-auto flex max-w-[1220px] flex-wrap items-center justify-between gap-x-6 px-4 sm:px-8">
        <div className="flex min-h-[72px] items-center gap-3">
          <span className="grid size-10 place-items-center rounded-xl bg-[#174737] text-[#f6d899]"><Icon name="moon" size={24}/></span>
          <div><div className="font-display text-lg font-extrabold leading-tight">Waktu Salat</div><div className="text-sm">RUANG IBADAH</div></div>
        </div>
        <nav aria-label="Navigasi utama" className="order-last flex w-full flex-wrap gap-x-1 sm:order-none sm:w-auto">
          {primaryTabs.map(({label,icon}) => <button key={label} onClick={() => setTab(label)} aria-current={activeTab === label ? 'page' : undefined} className={`flex min-h-12 items-center gap-2 rounded-xl px-4 text-sm font-bold ${activeTab === label ? 'bg-[#deecdf] text-[#173c2d]' : 'hover:underline'}`}><Icon name={icon as IconName} size={17}/>{label}</button>)}
          <button onClick={() => setSidebarOpen(true)} className="flex min-h-12 items-center gap-2 rounded-xl px-4 text-sm font-bold bg-[#174737] text-white hover:bg-[#123e33]"><Icon name="menu" size={17}/> Menu Sidebar</button>
        </nav>
        <button onClick={() => setSettings(!settings)} aria-expanded={settings} aria-label="Pengaturan tampilan" className="grid size-11 place-items-center rounded-xl border border-[#879f91]"><Icon name="settings"/></button>
      </div>
    </header>

    {sidebarOpen && <div className="fixed inset-0 z-50 flex bg-black/60 backdrop-blur-sm" onClick={() => setSidebarOpen(false)}>
      <div className="w-80 max-w-[85vw] bg-white dark:bg-[#172b22] h-full p-6 flex flex-col gap-5 shadow-2xl" onClick={e => e.stopPropagation()}>
        <div className="flex justify-between items-center border-b pb-4">
          <div className="flex items-center gap-3">
            <span className="grid size-9 place-items-center rounded-xl bg-[#174737] text-[#f6d899]"><Icon name="moon" size={20}/></span>
            <div><div className="font-extrabold text-base">Waktu Salat</div><div className="text-xs text-emerald-700 dark:text-emerald-300">MENU SIDEBAR</div></div>
          </div>
          <button onClick={() => setSidebarOpen(false)} className="text-xl font-bold px-2">✕</button>
        </div>

        <div className="flex flex-col gap-2 overflow-y-auto">
          <div className="text-xs font-bold uppercase tracking-wider text-gray-500 mb-1">Navigasi Utama</div>
          {tabs.slice(0, 3).map(({label, icon}) => (
            <button key={label} onClick={() => { setTab(label); setSidebarOpen(false); }} className={`flex items-center gap-3 p-3 rounded-xl text-sm font-bold ${activeTab === label ? 'bg-[#deecdf] text-[#173c2d]' : 'hover:bg-gray-100 dark:hover:bg-gray-800'}`}>
              <Icon name={icon as IconName} size={18}/>{label}
            </button>
          ))}

          <div className="text-xs font-bold uppercase tracking-wider text-gray-500 mt-4 mb-1">Fitur Ibadah & Al-Qur'an</div>
          {tabs.slice(3).map(({label, icon}) => (
            <button key={label} onClick={() => { setTab(label); setSidebarOpen(false); }} className={`flex items-center gap-3 p-3 rounded-xl text-sm font-bold ${activeTab === label ? 'bg-[#deecdf] text-[#173c2d]' : 'hover:bg-gray-100 dark:hover:bg-gray-800'}`}>
              <Icon name={icon as IconName} size={18}/>{label}
            </button>
          ))}
        </div>
      </div>
    </div>}

    <main className="mx-auto max-w-[1220px] px-4 pb-10 pt-7 sm:px-8 lg:pt-10">
      {settings && <section className="mb-5 flex flex-col gap-4 rounded-2xl border border-[#879f91] p-4">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <div><h2 className="font-bold">Pengaturan pratinjau</h2><p className="text-sm">Tema dan suara pengingat berlaku selama halaman ini terbuka.</p></div>
          <button className="min-h-11 rounded-full bg-[#deecdf] px-4 text-sm font-bold text-[#173c2d]" onClick={() => setDark(!dark)}>Mode gelap: {dark ? 'Aktif' : 'Nonaktif'}</button>
        </div>
        <div className="flex flex-wrap items-center justify-between gap-3 border-t border-[#879f91]/40 pt-3">
          <div><h3 className="font-bold text-sm">Suara Azan & Pre-Alarm</h3><p className="text-xs">Pengingat awal sebelum masuk waktu salat.</p></div>
          <div className="flex gap-2">
            <button className={`px-3 py-1.5 rounded-lg text-xs font-bold ${audioAzan ? 'bg-[#174737] text-white' : 'bg-gray-200 text-black'}`} onClick={() => setAudioAzan(!audioAzan)}>Audio Azan: {audioAzan ? 'ON' : 'OFF'}</button>
            <select value={preAlarm} onChange={e => setPreAlarm(Number(e.target.value))} className="rounded-lg border px-2 py-1 text-xs font-bold bg-transparent">
              <option value={0}>Tanpa Pre-alarm</option>
              <option value={5}>Pre-alarm 5 min</option>
              <option value={10}>Pre-alarm 10 min</option>
              <option value={15}>Pre-alarm 15 min</option>
            </select>
          </div>
        </div>
      </section>}

      <div className="mb-6 flex flex-wrap items-end justify-between gap-4">
        <div><div className="mb-2 text-sm font-bold tracking-[.16em] uppercase">Pratinjau aplikasi · Data contoh</div><h1 className="font-display text-3xl font-extrabold tracking-tight sm:text-5xl">{activeTab === 'Home' ? 'Jadwal waktu salat' : activeTab === 'Kiblat' ? 'Kompas & Peta Kiblat' : activeTab === "Qur'an" ? "Al-Qur'an Digital 30 Juz" : activeTab === 'Puasa' ? 'Kalender & Niat Puasa' : activeTab === 'Imsakiyah' ? 'Jadwal Imsakiyah Ramadan' : activeTab === 'Tasbih' ? 'Tasbih Digital' : activeTab === 'Doa' ? 'Niat & doa harian' : 'Kalender & Libur Nasional'}</h1></div>
        <label className={`flex min-h-12 items-center gap-2 rounded-xl border border-[#879f91] px-3 text-sm font-bold ${dark ? 'bg-[#172b22]' : 'bg-[#fffef8]'}`}><Icon name="pin"/><select aria-label="Kota" value={cityIndex} onChange={e => setCity(Number(e.target.value))} className="min-h-11 bg-transparent">{cities.map((c,i) => <option key={c.name} value={i} className="text-[#19362b]">{c.name}, Indonesia</option>)}</select></label>
      </div>

      {activeTab === 'Home' ? <>
        <div className="grid gap-4 lg:grid-cols-[2.18fr_1fr]">
          <section className="relative isolate overflow-hidden rounded-[26px] bg-[#123e33] p-6 text-[#fffef5] sm:p-8">
            <Mosque/>
            <div className="relative">
              <div className="mb-4 inline-flex items-center gap-2 rounded-full border border-[#729482] bg-[#204c3e] px-3 py-1.5 text-sm font-bold text-[#ffe1a1]"><span className="size-2 rounded-full bg-[#ffe1a1]"/> Salat berikutnya</div>
              <h2 className="font-display text-3xl font-extrabold sm:text-4xl">{prayers[nextIndex]}</h2>
              <div className="mt-1 font-display text-[clamp(2.1rem,6vw,3.75rem)] font-extrabold leading-tight tracking-tight tabular-nums">{format(Math.floor(remaining / 3600))}:{format(Math.floor(remaining / 60) % 60)}:{format(remaining % 60)}</div>
              <p className="mt-2 text-sm font-medium text-[#e1eade]">{next < 0 ? 'Besok' : 'Hari ini'} &nbsp;·&nbsp; {city.times[nextIndex]} {cityIndex === 2 ? 'WITA' : 'WIB'}</p>
            </div>
          </section>

          <section className={`flex flex-col justify-center rounded-[26px] border p-6 sm:p-8 ${dark ? 'border-[#445e50] bg-[#172b22]' : 'border-[#dce4d7] bg-[#fffef8]'}`}>
            <span className={`mb-4 grid size-11 place-items-center rounded-xl ${dark ? 'bg-[#293f34]' : 'bg-[#e8efe1]'}`}><Icon name="calendar"/></span>
            <div className="mb-1 text-sm font-bold tracking-[.13em] uppercase">Hari ini</div>
            <h2 className="font-display text-xl font-extrabold sm:text-2xl">{date}</h2>
            <p className="mt-2 text-sm font-semibold text-[#123e33] dark:text-[#a7d6be]">{hijri}</p>
          </section>
        </div>

        <section className="mt-8">
          <h2 className="font-display text-2xl font-extrabold">Waktu hari ini</h2>
          <p className="mb-4 mt-1 text-sm">Jam lokal di {city.name}</p>
          <ul className={`divide-y overflow-hidden rounded-2xl border ${dark ? 'divide-[#385044] border-[#445e50] bg-[#172b22]' : 'divide-[#e3e8dd] border-[#dce4d7] bg-[#fffef8]'}`}>
            {prayers.map((name,i) => <li key={name} className={`flex min-h-[57px] items-center gap-3 px-4 py-2 ${i === current ? (dark ? 'bg-[#2a4a3d]' : 'bg-[#e1eee2]') : ''}`}>
              <span className={`grid size-9 shrink-0 place-items-center rounded-lg ${dark ? 'bg-[#293f34]' : 'bg-[#edf1e7]'}`}><Icon name={icons[i]} size={18}/></span>
              <div className="flex flex-1 flex-wrap items-center gap-x-3"><span className="font-bold">{name}</span>{i === current && <span className="rounded-full bg-[#1b4e3d] px-2 py-0.5 text-xs font-bold text-white">Periode aktif</span>}</div>
              <span className="font-display text-lg font-extrabold tabular-nums">{city.times[i]}</span>
            </li>)}
          </ul>
        </section>
      </> : <section className={`rounded-[26px] border p-6 sm:p-8 ${dark ? 'border-[#445e50] bg-[#172b22]' : 'border-[#dce4d7] bg-[#fffef8]'}`}>
        {activeTab === 'Kalender' && <>
          <div className="mb-4 flex flex-wrap gap-2 border-b pb-3">
            <button className={`px-4 py-2 rounded-xl text-sm font-bold ${calMode === 'monthly' ? 'bg-[#123e33] text-white' : 'border'}`} onClick={() => setCalMode('monthly')}>Tampilan Bulanan</button>
            <button className={`px-4 py-2 rounded-xl text-sm font-bold ${calMode === 'weekly' ? 'bg-[#123e33] text-white' : 'border'}`} onClick={() => setCalMode('weekly')}>Tampilan Mingguan</button>
          </div>

          <div className="mb-6 rounded-2xl border p-4 bg-white/50 dark:bg-black/20">
            <div className="mb-3 text-center text-lg font-extrabold">Desember 2026</div>
            <div className="grid grid-cols-7 text-center text-xs font-bold text-gray-500 mb-2">
              <span>Sen</span><span>Sel</span><span>Rab</span><span>Kam</span><span>Jum</span><span>Sab</span><span className="text-red-600">Min</span>
            </div>
            <div className="grid grid-cols-7 gap-1 text-center text-sm font-bold">
              {Array.from({ length: firstDayOffset }).map((_, i) => <div key={`empty-${i}`} />)}
              {monthDays.map(d => {
                const isSelected = d === selectedDay
                const isHoliday = holidays[d]
                return <button
                  key={d}
                  onClick={() => setSelectedDay(d)}
                  className={`relative flex flex-col items-center justify-center size-10 rounded-full mx-auto font-bold ${isSelected ? 'bg-[#123e33] text-white' : isHoliday ? 'text-red-600 hover:bg-red-50' : 'hover:bg-gray-100 dark:hover:bg-gray-800'}`}
                >
                  <span>{d}</span>
                  {isHoliday && <span className="absolute bottom-1 size-1.5 rounded-full bg-red-600" />}
                </button>
              })}
            </div>
          </div>

          <div className="rounded-2xl border border-[#123e33] p-5 bg-[#123e33]/5 dark:bg-[#123e33]/20">
            <div className="flex flex-wrap items-center justify-between gap-2 border-b pb-3 mb-3">
              <div>
                <h3 className="text-lg font-extrabold">{selectedDay} Desember 2026</h3>
                <p className="text-xs font-semibold text-[#123e33] dark:text-[#a7d6be]">{selectedDay - 9} Rajab 1448 H · {city.name}</p>
              </div>
              {holidays[selectedDay] && <span className="rounded-lg bg-red-600 px-3 py-1 text-xs font-bold text-white">🚩 Libur: {holidays[selectedDay]}</span>}
            </div>
            <p className="mb-3 text-xs font-bold uppercase tracking-wider text-[#123e33] dark:text-[#a7d6be]">Jadwal Salat Tanggal Ini:</p>
            <ul className="grid gap-2 sm:grid-cols-2">
              {prayers.map((p,i) => <li key={p} className="flex justify-between gap-4 rounded-xl border border-[#879f91] p-3 bg-white dark:bg-[#172b22]"><b>{p}</b><span className="font-mono">{city.times[i]}</span></li>)}
            </ul>
          </div>
        </>}

        {activeTab === "Qur'an" && (
          selectedSurah ? (
            <div className="flex flex-col gap-4">
              <button onClick={() => setSelectedSurah(null)} className="self-start rounded-xl border px-3 py-1.5 text-xs font-bold">◄ Kembali ke Daftar Surah</button>
              <div className="rounded-2xl bg-[#123e33] p-6 text-white text-center">
                <div className="text-xs text-[#ffe1a1] font-bold">SURAH KE-{selectedSurah.nomor}</div>
                <h2 className="text-2xl font-extrabold">{selectedSurah.latin} ({selectedSurah.arabic})</h2>
                <p className="text-xs text-emerald-200 mt-1">{selectedSurah.arti} · {selectedSurah.tempat.toUpperCase()} ({selectedSurah.ayat} AYAT)</p>
              </div>
              <div className="my-2 text-center text-2xl font-bold text-[#123e33] dark:text-[#a7d6be]">بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ</div>
              <div className="rounded-2xl border p-4 bg-white dark:bg-[#172b22] flex flex-col gap-3">
                <div className="flex justify-between text-xs font-bold"><span className="rounded bg-[#123e33] px-2 py-0.5 text-white">Ayat 1</span><span>🔖 Terakhir Dibaca</span></div>
                <div className="text-right text-3xl font-bold text-[#123e33] dark:text-[#a7d6be]">الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ</div>
                <div className="text-sm font-semibold text-emerald-800 dark:text-emerald-300">Al-ḥamdu lillāhi rabbil-‘ālamīn.</div>
                <div className="text-xs text-gray-700 dark:text-gray-300">Segala puji bagi Allah, Tuhan seluruh alam.</div>
              </div>
            </div>
          ) : (
            <div className="flex flex-col gap-4">
              <div className="rounded-2xl bg-[#123e33]/10 p-4 border border-[#123e33]/30 flex justify-between items-center">
                <div>
                  <div className="text-xs font-bold text-[#123e33] dark:text-[#a7d6be]">📖 Lanjutkan Membaca</div>
                  <div className="font-extrabold text-sm">Surah Al-Kahf · Ayat 1</div>
                </div>
                <button onClick={() => setSelectedSurah(sampleSurahs[1])} className="rounded-xl bg-[#123e33] px-3 py-1.5 text-xs font-bold text-white">Buka ►</button>
              </div>
              <input type="text" placeholder="🔍 Cari nama atau nomor Surah..." className="w-full rounded-xl border p-3 text-sm font-bold bg-transparent" />
              <div className="grid gap-3">
                {sampleSurahs.map(s => (
                  <div key={s.nomor} onClick={() => setSelectedSurah(s)} className="cursor-pointer rounded-2xl border p-4 hover:border-[#123e33] flex justify-between items-center bg-white dark:bg-[#172b22]">
                    <div className="flex items-center gap-3">
                      <span className="grid size-9 place-items-center rounded-full bg-[#deecdf] text-xs font-extrabold text-[#123e33]">{s.nomor}</span>
                      <div>
                        <div className="font-bold">{s.latin}</div>
                        <div className="text-xs text-gray-500">{s.arti} · {s.tempat.toUpperCase()} ({s.ayat} AYAT)</div>
                      </div>
                    </div>
                    <span className="text-xl font-bold text-[#123e33] dark:text-[#a7d6be]">{s.arabic}</span>
                  </div>
                ))}
              </div>
            </div>
          )
        )}

        {activeTab === 'Puasa' && <div className="flex flex-col gap-4">
          <div className="rounded-2xl border p-4 bg-[#123e33]/10 border-[#123e33]/30">
            <h3 className="font-bold text-[#123e33] dark:text-[#a7d6be]">🔔 Pengingat Sahur & Berbuka</h3>
            <p className="text-xs text-gray-600 dark:text-gray-300 mt-1">Pengingat sahur 30 menit sebelum Subuh & suara azan waktu Maghrib.</p>
          </div>
          <div className="grid gap-3">
            <div className="rounded-xl border p-4 bg-white dark:bg-[#172b22] flex justify-between items-center">
              <div><div className="font-bold">Puasa Senin - Kamis</div><div className="text-xs text-gray-500">Setiap Hari Senin & Kamis</div></div>
              <span className="rounded bg-[#123e33] px-2 py-1 text-xs text-white font-bold">Sunnah</span>
            </div>
            <div className="rounded-xl border p-4 bg-white dark:bg-[#172b22] flex justify-between items-center">
              <div><div className="font-bold">Puasa Ayyamul Bidh</div><div className="text-xs text-gray-500">13, 14, 15 Rajab 1448 H</div></div>
              <span className="rounded bg-[#123e33] px-2 py-1 text-xs text-white font-bold">Sunnah</span>
            </div>
          </div>
        </div>}

        {activeTab === 'Imsakiyah' && <div className="flex flex-col gap-4">
          <div className="rounded-2xl bg-[#123e33] p-5 text-white text-center">
            <div className="text-xs text-[#ffe1a1] font-bold">RAMADAN 1448 H</div>
            <h2 className="text-xl font-extrabold">JADWAL IMSAKIYAH 30 HARI</h2>
            <p className="text-xs text-emerald-200 mt-1">Wilayah: {city.name} dan Sekitarnya</p>
          </div>
          <div className="divide-y overflow-hidden rounded-xl border bg-white dark:bg-[#172b22]">
            {Array.from({ length: 5 }).map((_, i) => (
              <div key={i} className="flex justify-between items-center p-3 text-xs">
                <div><b>Ramadan ke-{i + 1}</b><div className="text-gray-500">{i + 1} Maret 2027</div></div>
                <div>Imsak: <b>04:22</b></div>
                <div>Subuh: <b>04:32</b></div>
                <div className="rounded bg-[#123e33] px-2 py-1 text-white font-bold">Maghrib: 18:06</div>
              </div>
            ))}
          </div>
        </div>}

        {activeTab === 'Tasbih' && <div className="flex flex-col items-center gap-5 text-center">
          <select value={dzikirIdx} onChange={e => { setDzikirIdx(Number(e.target.value)); setCount(0); }} className="rounded-xl border p-2 text-sm font-bold bg-transparent">
            {dzikirList.map((d, i) => <option key={d.name} value={i} className="text-[#19362b]">{d.name} ({d.target}x)</option>)}
          </select>
          <div className="text-3xl font-bold text-[#123e33] dark:text-[#a7d6be]">{activeDzikir.arabic}</div>
          <button onClick={() => setCount(count + 1)} className="grid size-48 place-items-center rounded-full bg-[#123e33] text-white shadow-xl hover:scale-105 transition-transform border-4 border-[#D4AF37]">
            <div>
              <div className="text-5xl font-extrabold">{count}</div>
              <div className="text-xs text-[#ffe1a1]">Target: {activeDzikir.target}x</div>
            </div>
          </button>
          {count >= activeDzikir.target && <div className="rounded-full bg-emerald-600 px-4 py-1 text-xs font-bold text-white">🎉 Target {count} Dzikir Selesai!</div>}
          <button onClick={() => setCount(0)} className="rounded-xl border px-4 py-2 text-sm font-bold">Reset Hitungan</button>
        </div>}

        {activeTab === 'Kiblat' && <div className="flex flex-col items-center gap-6 text-center">
          <div className="relative grid size-64 place-items-center rounded-full border-4 border-[#123e33] bg-white dark:bg-[#172b22] shadow-xl">
            <div className="absolute top-2 font-bold text-xs text-[#123e33] dark:text-[#a7d6be]">U (Utara)</div>
            <div className="absolute right-2 font-bold text-xs text-gray-400">T</div>
            <div className="absolute bottom-2 font-bold text-xs text-gray-400">S</div>
            <div className="absolute left-2 font-bold text-xs text-gray-400">B</div>
            <div className="size-full flex items-center justify-center transition-transform duration-300" style={{ transform: `rotate(295deg)` }}>
              <div className="flex flex-col items-center">
                <div className="text-2xl font-bold text-[#D4AF37]">🕋 295°</div>
                <div className="w-1 h-20 bg-[#D4AF37] rounded-full" />
              </div>
            </div>
          </div>
          <div>
            <h2 className="font-display text-2xl font-extrabold">295° Barat-Laut (WNW)</h2>
            <p className="mt-1 text-sm text-gray-600 dark:text-gray-300">Arah Kiblat presisi untuk {city.name}. Di aplikasi Android, jarum kompas berputar otomatis mengikuti pergerakan sensor HP Anda.</p>
          </div>
        </div>}

        {activeTab === 'Doa' && <><h2 className="font-display text-xl font-extrabold">Doa memohon ilmu</h2><p dir="rtl" lang="ar" className="my-5 text-right text-4xl">رَبِّ زِدْنِي عِلْمًا</p><p className="font-bold">Rabbi zidnī ‘ilmā.</p><p>Ya Tuhanku, tambahkanlah ilmu kepadaku. (QS. Taha: 114)</p></>}
      </section>}
    </main>
  </div>
}
