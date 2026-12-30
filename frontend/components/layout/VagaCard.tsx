import type { Vaga } from '../../features/jobs/components/type/index.ts'
import Badge from '../ui/Badge';
import ScoreBar from './ScoreBar';

interface VagaCardProps {
  vaga: Vaga;
  selected: boolean;
  onClick: () => void;
}

function getFiltrosAtivos(vaga: Vaga): string[] {
  const labels: string[] = [];
  if (vaga.filtrosDiversidade.mulheres) labels.push('Mulheres');
  if (vaga.filtrosDiversidade.pessoasNegras) labels.push('Pessoas negras');
  if (vaga.filtrosDiversidade.pcd) labels.push('PcD');
  if (vaga.filtrosDiversidade.lgbtqia) labels.push('LGBTQIA+');
  if (labels.length === 0) labels.push('Inclusiva');
  return labels;
}

export default function VagaCard({ vaga, selected, onClick }: VagaCardProps) {
  const filtros = getFiltrosAtivos(vaga);

  return (
    <div
      onClick={onClick}
      style={{
        padding: '14px 16px',
        borderBottom: '0.5px solid var(--color-border)',
        borderLeft: selected ? '2px solid var(--color-brand-primary)' : '2px solid transparent',
        background: selected ? 'var(--color-brand-soft)' : 'var(--color-surface)',
        cursor: 'pointer',
        transition: 'background 0.15s',
      }}
    >
      <p style={{ fontSize: 13, fontWeight: 500, color: '#111', marginBottom: 4 }}>
        {vaga.titulo}
      </p>
      <p style={{ fontSize: 12, color: 'var(--color-brand-primary)', marginBottom: 4 }}>{vaga.area}</p>
      <p style={{ fontSize: 11, color: 'var(--color-text-disabled)', marginBottom: 8 }}>
        📍 {vaga.modalidade} · {vaga.regiao}
      </p>

      <div style={{ display: 'flex', flexWrap: 'wrap', gap: 4, marginBottom: 4 }}>
        <Badge label={vaga.nivel} variant="nivel" />
        {filtros.slice(0, 2).map((f) => (
          <Badge key={f} label={f} variant="diversidade" />
        ))}
        <Badge label={`ESG ${vaga.esgMatch}%`} variant="esg" />
      </div>

      <ScoreBar score={vaga.esgMatch} />
    </div>
  );
}
