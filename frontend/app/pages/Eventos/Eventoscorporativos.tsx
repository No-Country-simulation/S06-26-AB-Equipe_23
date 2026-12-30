import { useEffect, useState } from 'react';
import AppLayout from '../../../components/layout/AppLayout';
import { buscarExperienciasMvp } from '../../../lib/appbitApi';
import type { ExperienciaEstruturanteMvp } from '../../../lib/appbitTypes';
import { formatarTextoMvp } from '../../../lib/formatarTextoMvp';

function formatarData(data: string) {
  if (!data.includes('-')) return data;
  return data.split('-').reverse().join('/');
}

export default function EventosCorporativosPage() {
  const [eventos, setEventos] = useState<ExperienciaEstruturanteMvp[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    buscarExperienciasMvp()
      .then((data) => {
        setEventos(data);
        setError(null);
      })
      .catch((err) => {
        console.error('Erro ao carregar eventos:', err);
        setError('Não foi possível carregar os eventos corporativos do backend.');
      })
      .finally(() => setLoading(false));
  }, []);

  return (
    <AppLayout activeNav="Eventos">
      <section style={{ flex: 1, overflowY: 'auto', background: 'var(--color-bg)', padding: '24px 32px' }}>
        <div style={{ marginBottom: 24 }}>
          <span style={{ display: 'inline-block', background: '#e0f2fe', color: '#0369a1', borderRadius: 6, padding: '5px 10px', fontSize: 11, fontWeight: 700, textTransform: 'uppercase', letterSpacing: '0.05em', marginBottom: 12 }}>
            Experiências Estruturantes · MVP
          </span>
          <h1 style={{ fontSize: 24, fontWeight: 600, color: 'var(--color-heading-alt)', margin: '0 0 6px 0' }}>Eventos Corporativos de Diversidade</h1>
          <p style={{ color: 'var(--color-text-subtle)', fontSize: 13, margin: 0 }}>
            Painéis e palestras com líderes de grupos sub-representados para inspirar a cultura interna da empresa.
          </p>
        </div>

        {loading && (
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(300px, 1fr))', gap: 16 }}>
            {[1, 2, 3].map((i) => (
              <article key={i} style={{ background: 'var(--color-surface)', border: '1px solid var(--color-border-soft)', borderRadius: 12, padding: 18, display: 'flex', flexDirection: 'column', gap: 10 }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', gap: 8 }}>
                  <div className="skeleton" style={{ width: 50, height: 20 }} />
                  <div className="skeleton" style={{ width: 70, height: 20 }} />
                </div>
                <div className="skeleton" style={{ width: '80%', height: 20 }} />
                <div className="skeleton" style={{ width: '50%', height: 14 }} />
                <div className="skeleton" style={{ width: '100%', height: 40 }} />
                <div style={{ borderTop: '1px solid var(--color-bg-muted)', paddingTop: 10, marginTop: 4, display: 'grid', gap: 6 }}>
                  <div className="skeleton" style={{ width: '60%', height: 12 }} />
                  <div className="skeleton" style={{ width: '75%', height: 12 }} />
                </div>
              </article>
            ))}
          </div>
        )}
        {error && <p style={{ color: 'var(--color-danger)', fontWeight: 600 }}>{error}</p>}

        {!loading && !error && (
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(300px, 1fr))', gap: 16 }}>
            {eventos.map((evento) => (
              <article key={evento.evento_id} style={{ background: 'var(--color-surface)', border: '1px solid var(--color-border-soft)', borderRadius: 12, padding: 18, boxShadow: '0 1px 3px rgba(15, 23, 42, 0.06)' }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', gap: 8, marginBottom: 12 }}>
                  <span style={{ fontSize: 11, fontWeight: 600, background: 'var(--color-bg)', color: 'var(--color-text-subtle)', padding: '4px 8px', borderRadius: 6, border: '1px solid var(--color-border-soft)' }}>
                    ID {evento.evento_id}
                  </span>
                  <span style={{ fontSize: 11, fontWeight: 600, background: 'var(--color-brand-soft)', color: 'var(--color-brand-primary)', padding: '4px 8px', borderRadius: 6 }}>
                    {formatarTextoMvp(evento.local).split(' - ')[0]}
                  </span>
                </div>
                <h2 style={{ fontSize: 15, fontWeight: 700, color: 'var(--color-ink-strong)', margin: '0 0 8px 0' }}>
                  {formatarTextoMvp(evento.nome_evento)}
                </h2>
                <p style={{ fontSize: 12, color: 'var(--color-text-secondary)', lineHeight: 1.45 }}>
                  <strong>Tema:</strong> {formatarTextoMvp(evento.tema_palestra)}
                </p>
                <p style={{ fontSize: 12, color: 'var(--color-text-secondary)', lineHeight: 1.45, minHeight: 52 }}>
                  {formatarTextoMvp(evento.detalhes)}
                </p>
                <div style={{ borderTop: '1px solid var(--color-bg-muted)', paddingTop: 10, marginTop: 10, display: 'grid', gap: 5, fontSize: 12, color: 'var(--color-text-secondary)' }}>
                  <span>🗓️ {formatarData(evento.data)} · {evento.horario}</span>
                  <span>📍 {formatarTextoMvp(evento.local)}</span>
                  <span>👥 {formatarTextoMvp(evento.palestrantes)}</span>
                </div>
              </article>
            ))}
          </div>
        )}
      </section>
    </AppLayout>
  );
}
