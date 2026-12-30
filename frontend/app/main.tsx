import { sentryRootOptions } from './sentry'
import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import './index.css'
import AppRouter from './routes/router.tsx'

createRoot(document.getElementById('root')!, sentryRootOptions).render(
  <StrictMode>
    <AppRouter />
  </StrictMode>,
)
