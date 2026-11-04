import { useEffect, useId, useState } from 'react'
import { Dialog, Sidebar, Topbar } from '../../components/ui/index.js'
import { useMediaQuery } from '../../shared/hooks/useMediaQuery.js'
import { DESKTOP_QUERY } from '../../shared/utils/breakpoints.js'

export default function DashboardLayout({ children, navigation = [], breadcrumbs = [], userMenu, sidebarLabel = 'Workspace', sidebarSupport, sidebarFooter, footer }) {
  const desktop = useMediaQuery(DESKTOP_QUERY)
  const [navigationOpen, setNavigationOpen] = useState(false)
  const navigationId = useId()
  useEffect(() => {
    const media = window.matchMedia?.(DESKTOP_QUERY)
    const closeOnBreakpointChange = () => setNavigationOpen(false)
    media?.addEventListener('change', closeOnBreakpointChange)
    return () => media?.removeEventListener('change', closeOnBreakpointChange)
  }, [])
  return <div className="dashboard-layout"><a className="skip-link" href="#main">Skip to content</a>
    {desktop && <div className="dashboard-sidebar"><Sidebar items={navigation} label={sidebarLabel} support={sidebarSupport} footer={sidebarFooter} /></div>}
    <div className="dashboard-workspace"><Topbar breadcrumbs={breadcrumbs} userMenu={userMenu} navigationId={navigationId} navigationExpanded={!desktop && navigationOpen} onMenuClick={desktop ? undefined : () => setNavigationOpen(true)} /><main id="main" className="dashboard-content">{children}</main>{footer && <footer className="dashboard-footer">{footer}</footer>}</div>
    <Dialog id={navigationId} open={!desktop && navigationOpen} onClose={() => setNavigationOpen(false)} title="Workspace navigation" variant="drawer"><Sidebar showBrand={false} items={navigation} label={sidebarLabel} support={sidebarSupport} footer={sidebarFooter} onNavigate={() => setNavigationOpen(false)} /></Dialog>
  </div>
}
