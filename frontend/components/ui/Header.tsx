interface HeaderProps {
  activeNav?: string;
  onNavChange?: (nav: string) => void;
  sidebarAberta?: boolean;
  onToggleSidebar?: () => void;
  onLogout?: () => void;
}

export default function Header({ sidebarAberta = true, onToggleSidebar, onLogout }: HeaderProps) {
  return (
    <header style={{
      background: 'var(--color-surface)',
      borderBottom: '0.5px solid var(--color-border)',
      padding: '12px 20px',
      display: 'flex',
      alignItems: 'center',
      gap: '16px',
      position: 'sticky',
      top: 0,
      zIndex: 50,
    }}>
      {onToggleSidebar && (
        <button
          onClick={onToggleSidebar}
          aria-label={sidebarAberta ? 'Fechar menu lateral' : 'Abrir menu lateral'}
          aria-expanded={sidebarAberta}
          style={{
            display: 'inline-flex',
            flexDirection: 'column',
            justifyContent: 'center',
            gap: 4,
            width: 32,
            height: 32,
            border: 'none',
            borderRadius: 8,
            background: 'transparent',
            cursor: 'pointer',
            padding: 6,
            flexShrink: 0,
          }}
        >
          <span style={{ display: 'block', width: 18, height: 2, background: 'var(--color-text-strong-alt)', borderRadius: 2 }} />
          <span style={{ display: 'block', width: 18, height: 2, background: 'var(--color-text-strong-alt)', borderRadius: 2 }} />
          <span style={{ display: 'block', width: 18, height: 2, background: 'var(--color-text-strong-alt)', borderRadius: 2 }} />
        </button>
      )}

      <button
        type="button"
        onClick={() => {
          if (typeof window !== 'undefined') {
            window.location.href = '/vagas';
          }
        }}
        style={{
          display: 'flex',
          alignItems: 'center',
          gap: '8px',
          background: 'none',
          border: 'none',
          cursor: 'pointer',
          padding: 0,
        }}
        aria-label="Ir para a página inicial"
      >
        <div style={{
          width: 32, height: 32,
          background: 'linear-gradient(135deg, var(--color-brand-primary) 0%, var(--color-brand-mid) 100%)',
          borderRadius: 8,
          display: 'flex', alignItems: 'center', justifyContent: 'center',
          color: 'var(--color-surface)', fontWeight: 700, fontSize: 15,
          boxShadow: '0 2px 4px rgba(var(--color-brand-rgb), 0.25)',
        }}>B</div>
        <span style={{ fontSize: 18, fontWeight: 700, color: 'var(--color-heading)', letterSpacing: '-0.02em' }}>
          app<span style={{ color: 'var(--color-brand-primary)' }}>BiT</span>
        </span>
      </button>

      <div style={{ marginLeft: 'auto', display: 'flex', alignItems: 'center', gap: 12 }}>
        <div style={{
          width: 34, height: 34,
          borderRadius: '50%',
          background: 'var(--color-brand-soft)',
          border: '1px solid var(--color-brand-soft-hover)',
          display: 'flex', alignItems: 'center', justifyContent: 'center',
          color: 'var(--color-brand-hover)', fontSize: 13, fontWeight: 600,
        }} title="Perfil do Recrutador / RH">RH</div>
        {onLogout && (
          <button
            type="button"
            onClick={onLogout}
            style={{
              border: '1px solid #d1d5db',
              borderRadius: 6,
              background: 'var(--color-surface)',
              color: 'var(--color-text-strong-alt)',
              padding: '6px 12px',
              cursor: 'pointer',
              fontSize: 12,
              fontWeight: 500,
              transition: 'all 0.15s ease-in-out',
            }}
            onMouseEnter={(e) => {
              e.currentTarget.style.background = 'var(--color-danger-bg)';
              e.currentTarget.style.color = 'var(--color-danger)';
              e.currentTarget.style.borderColor = 'var(--color-danger-border-strong)';
            }}
            onMouseLeave={(e) => {
              e.currentTarget.style.background = 'var(--color-surface)';
              e.currentTarget.style.color = 'var(--color-text-strong-alt)';
              e.currentTarget.style.borderColor = '#d1d5db';
            }}
          >
            Sair
          </button>
        )}
      </div>
    </header>
  );
}
