import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import { RouterProvider } from 'react-router-dom'
import { router } from './app/router/index.jsx'
import '@fontsource-variable/inter/wght.css'
import './styles/tokens.css'
import './styles/typography.css'
import './styles/global.css'
import './styles/components.css'
import './styles/layouts.css'
import './styles/preview.css'

createRoot(document.getElementById('root')).render(
  <StrictMode><RouterProvider router={router} /></StrictMode>,
)
