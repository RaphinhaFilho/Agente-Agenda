import { useEffect, useState } from 'react';
import { toast } from 'sonner';
import { Badge } from '@/components/ui/Badge';
import { Button } from '@/components/ui/Button';
import { EmptyState } from '@/components/ui/EmptyState';
import { ErrorState } from '@/components/ui/ErrorState';
import { FormField } from '@/components/ui/FormField';
import { Input } from '@/components/ui/Input';
import { LoadingState } from '@/components/ui/LoadingState';
import { PageHeader } from '@/components/ui/PageHeader';
import { Textarea } from '@/components/ui/Textarea';
import { useEnviarPdfMeuGrupo, useMeuGrupo, useSalvarProjetoMeuGrupo } from '@/hooks/useProjeto';
import { toApiError } from '@/lib/errors';
import { meuGrupoService } from '@/services/meuGrupoService';

export function ProjetoPage() {
  const { data, isLoading, error, refetch } = useMeuGrupo();
  const salvar = useSalvarProjetoMeuGrupo(Boolean(data?.projeto));
  const enviar = useEnviarPdfMeuGrupo();
  const [titulo, setTitulo] = useState('');
  const [descricao, setDescricao] = useState('');
  const [link, setLink] = useState('');

  useEffect(() => {
    if (data?.projeto) {
      setTitulo(data.projeto.titulo);
      setDescricao(data.projeto.descricao ?? '');
      setLink(data.projeto.link ?? '');
    }
  }, [data]);

  if (isLoading) return <LoadingState />;
  if (error) return <ErrorState message={toApiError(error).message} onRetry={() => void refetch()} />;
  if (!data) {
    return (
      <>
        <PageHeader title="Projeto" />
        <EmptyState title="Você ainda não está em um grupo" />
      </>
    );
  }

  return (
    <>
      <PageHeader
        title="Projeto"
        description={
          data.representanteDoAluno
            ? 'Você é o representante: pode cadastrar, editar e enviar o PDF.'
            : 'Consulta do projeto do seu grupo. Somente o representante pode editar.'
        }
        actions={
          data.representanteDoAluno ? <Badge tone="info">Representante</Badge> : <Badge>Somente leitura</Badge>
        }
      />
      {!data.projeto && !data.representanteDoAluno ? <EmptyState title="O grupo ainda não cadastrou um projeto" /> : null}
      {data.projeto ? (
        <div className="mb-6 rounded-xl border border-slate-200 bg-white p-5 text-sm">
          <p>
            <strong>Título:</strong> {data.projeto.titulo}
          </p>
          <p className="mt-2">
            <strong>Descrição:</strong> {data.projeto.descricao || '—'}
          </p>
          <p className="mt-2">
            <strong>Arquivo:</strong> {data.projeto.possuiArquivo ? data.projeto.nomeArquivo : 'Nenhum PDF enviado'}
          </p>
          {data.projeto.possuiArquivo ? (
            <Button
              className="mt-3"
              variant="secondary"
              onClick={async () => {
                const blob = await meuGrupoService.baixarArquivo();
                const url = URL.createObjectURL(blob);
                const a = document.createElement('a');
                a.href = url;
                a.download = data.projeto?.nomeArquivo || 'projeto.pdf';
                a.click();
                URL.revokeObjectURL(url);
              }}
            >
              Baixar PDF
            </Button>
          ) : null}
        </div>
      ) : null}
      {data.representanteDoAluno ? (
        <form
          className="max-w-xl space-y-4 rounded-xl border border-slate-200 bg-white p-6"
          onSubmit={async (event) => {
            event.preventDefault();
            try {
              await salvar.mutateAsync({ titulo, descricao, link });
              toast.success('Projeto salvo.');
            } catch (err) {
              toast.error(toApiError(err).message);
            }
          }}
        >
          <FormField label="Título" htmlFor="titulo">
            <Input id="titulo" value={titulo} onChange={(event) => setTitulo(event.target.value)} />
          </FormField>
          <FormField label="Descrição" htmlFor="descricao">
            <Textarea id="descricao" value={descricao} onChange={(event) => setDescricao(event.target.value)} />
          </FormField>
          <FormField label="Link" htmlFor="link">
            <Input id="link" value={link} onChange={(event) => setLink(event.target.value)} />
          </FormField>
          <Button type="submit" loading={salvar.isPending}>
            {data.projeto ? 'Atualizar projeto' : 'Cadastrar projeto'}
          </Button>
          <FormField label="PDF do projeto" htmlFor="arquivo">
            <Input
              id="arquivo"
              type="file"
              accept="application/pdf"
              onChange={async (event) => {
                const arquivo = event.target.files?.[0];
                if (!arquivo) return;
                try {
                  await enviar.mutateAsync(arquivo);
                  toast.success('PDF enviado.');
                } catch (err) {
                  toast.error(toApiError(err).message);
                }
              }}
            />
          </FormField>
        </form>
      ) : null}
    </>
  );
}
