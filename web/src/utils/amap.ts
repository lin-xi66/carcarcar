interface AmapGeocodeResult {
  geocodes?: Array<{ location: { lng: number; lat: number } }>
}

declare global {
  interface Window {
    AMap?: {
      Map: new (
        container: string | HTMLElement,
        options: Record<string, unknown>
      ) => {
        add: (overlays: unknown[]) => void
        remove: (overlays: unknown[]) => void
        setZoom: (zoom: number) => void
        setCenter: (center: [number, number]) => void
        setFitView: (overlays?: unknown[]) => void
      }
      Marker: new (options: Record<string, unknown>) => {
        on?: (event: string, handler: () => void) => void
      }
      LngLat: new (lng: number, lat: number) => unknown
      Pixel: new (x: number, y: number) => unknown
      InfoWindow: new (options: Record<string, unknown>) => {
        open: (map: unknown, center: [number, number]) => void
      }
      Geocoder: new (options?: Record<string, unknown>) => {
        getLocation: (
          address: string,
          callback: (status: string, result: AmapGeocodeResult) => void,
        ) => void
      }
      plugin: (plugins: string | string[], callback: () => void) => void
    }
    __amapLoaderPromise?: Promise<void>
  }
}

export function loadAmap() {
  if (window.AMap) {
    return Promise.resolve()
  }

  if (window.__amapLoaderPromise) {
    return window.__amapLoaderPromise
  }

  window.__amapLoaderPromise = new Promise((resolve, reject) => {
    const script = document.createElement('script')
    // 在 URL 里预加载 Geocoder 插件，避免异步 plugin() 回调时机不可靠
    script.src = 'https://webapi.amap.com/maps?v=2.0&key=651accbbcfe5cfbf2fc4a7059baa8781&plugin=AMap.Geocoder'
    script.async = true
    script.onload = () => resolve()
    script.onerror = () => reject(new Error('地图脚本加载失败'))
    document.head.appendChild(script)
  })

  return window.__amapLoaderPromise
}

export interface GeocodedLocation {
  name: string
  lng: number
  lat: number
}

export function geocodeLocations(names: string[]): Promise<GeocodedLocation[]> {
  return new Promise((resolve) => {
    if (!window.AMap || !window.AMap.Geocoder || names.length === 0) {
      resolve([])
      return
    }

    const geocoder = new window.AMap.Geocoder({})
    const results: GeocodedLocation[] = []
    let pending = names.length

    const finish = () => { if (--pending === 0) resolve(results) }

    names.forEach((name) => {
      geocoder.getLocation(name, (status, result) => {
        if (status === 'complete' && result.geocodes?.length) {
          const loc = result.geocodes[0].location
          results.push({ name, lng: loc.lng, lat: loc.lat })
        }
        finish()
      })
    })
  })
}
