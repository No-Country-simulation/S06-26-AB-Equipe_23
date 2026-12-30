import { useEffect, useState } from 'react';
import AppLayout from '../../../components/layout/AppLayout';
import { buscarFormacoesMvp } from '../../../lib/appbitApi';
import type { FormacaoMvp } from '../../../lib/appbitTypes';
import { formatarTextoMvp } from '../../../lib/formatarTextoMvp';

export default function TrilhasCapacitacaoPage() {
  const [trilhas, setTrilhas] = useState<FormacaoMvp[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    buscarFormacoesMvp()
      .then((data) => {
        setTrilhas(data);
        setError(null);
      })
      .catch((err) => {
        console.error('Erro ao carregar trilhas:', err);
        setError('Não foi possível carregar as trilhas de capacitação do backend.');
      })
      .finally(() => setLoading(false));
  }, []);

  return (
    <AppLayout activeNav="Formações">
      <section style={{ flex: 1, overflowY: 'auto', background: 'var(--color-bg)', padding: '24px 32px' }}>
        <div style={{ marginBottom: 24 }}>
          <span style={{ display: 'inline-block', background: '#E8F5E9', color: '#2E7D32', borderRadius: 6, padding: '5px 10px', fontSize: 11, fontWeight: 700, textTransform: 'uppercase', letterSpacing: '0.05em', marginBottom: 12 }}>
            Formações · MVP
          </span>
          <h1 style={{ fontSize: 24, fontWeight: 600, color: 'var(--color-heading-alt)', margin: '0 0 6px 0' }}>Trilhas de Capacitação</h1>
          <p style={{ color: 'var(--color-text-subtle)', fontSize: 13, margin: 0 }}>
            Conteúdos para equipes de RH e lideranças criarem uma cultura inclusiva de dentro para fora.
          </p>
        </div>

        {loading && (
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(320px, 1fr))', gap: 16 }}>
            {[1, 2, 3].map((i) => (
              <article key={i} style={{ background: 'var(--color-surface)', border: '1px solid var(--color-border-soft)', borderRadius: 12, padding: 20, display: 'flex', flexDirection: 'column', gap: 12 }}>
                <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                  <div className="skeleton" style={{ width: 60, height: 20 }} />
                  <div className="skeleton" style={{ width: 80, height: 18 }} />
                </div>
                <div className="skeleton" style={{ width: '85%', height: 20 }} />
                <div className="skeleton" style={{ width: '100%', height: 48 }} />
                <div className="skeleton" style={{ width: '100%', height: 36, borderRadius: 8 }} />
              </article>
            ))}
          </div>
        )}
        {error && <p style={{ color: 'var(--color-danger)', fontWeight: 600 }}>{error}</p>}

        {!loading && !error && (
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(320px, 1fr))', gap: 16 }}>
            {trilhas.map((trilha) => (
              <article key={trilha.trilha_id} style={{ background: 'var(--color-surface)', border: '1px solid var(--color-border-soft)', borderRadius: 12, padding: 20, boxShadow: '0 1px 3px rgba(15, 23, 42, 0.06)' }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 12 }}>
                  <span style={{ fontSize: 11, fontWeight: 600, background: 'var(--color-brand-soft)', color: 'var(--color-brand-primary)', padding: '4px 8px', borderRadius: 6 }}>
                    ID {trilha.trilha_id}
                  </span>
                  <span style={{ fontSize: 12, fontWeight: 500, color: 'var(--color-text-subtle)' }}>⏱️ {trilha.carga_horaria}</span>
                </div>
                <h2 style={{ fontSize: 15, fontWeight: 700, color: 'var(--color-ink-strong)', margin: '0 0 8px 0' }}>
                  {formatarTextoMvp(trilha.nome_trilha)}
                </h2>
                <p style={{ fontSize: 13, color: 'var(--color-text-secondary)', lineHeight: 1.5, minHeight: 58 }}>
                  {formatarTextoMvp(trilha.descricao_conteudo)}
                </p>
                {trilha.link_midia && !trilha.link_midia.includes('example.com') ? (
                  <a href={trilha.link_midia} target="_blank" rel="noopener noreferrer" style={{ display: 'inline-flex', justifyContent: 'center', width: '100%', marginTop: 12, padding: '10px 14px', borderRadius: 8, background: 'var(--color-brand-primary)', color: 'var(--color-surface)', textDecoration: 'none', fontSize: 13, fontWeight: 600 }}>
                    Iniciar trilha
                  </a>
                ) : (
                  <button disabled style={{ width: '100%', marginTop: 12, padding: '10px 14px', borderRadius: 8, border: 'none', background: 'var(--color-bg-muted)', color: 'var(--color-text-light)', fontSize: 13, fontWeight: 600 }}>
                    Conteúdo demonstrativo
                  </button>
                )}
              </article>
            ))}
          </div>
        )}
      </section>
    </AppLayout>
  );
}
