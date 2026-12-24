import { useState } from 'react';
import { Button } from '@/components/ui/Button';
import { FormField } from '@/components/ui/FormField';
import { Input } from '@/components/ui/Input';
import type { AdicionarIntegranteRequest } from '@/types/api';

const vazio: AdicionarIntegranteRequest = {
  nome: '',
  email: '',
  matricula: '',
  curso: '',
};

interface CadastroIntegranteFormProps {
  loading?: boolean;
  onSubmit: (payload: AdicionarIntegranteRequest) => Promise<void>;
}

export function CadastroIntegranteForm({ loading, onSubmit }: CadastroIntegranteFormProps) {
  const [valores, setValores] = useState(vazio);

  return (
    <form
      className="mb-4 space-y-3 rounded-xl border border-slate-200 bg-white p-4"
      onSubmit={async (event) => {
        event.preventDefault();
        await onSubmit({
          matricula: valores.matricula.trim(),
          nome: valores.nome?.trim() || undefined,
          email: valores.email?.trim() || undefined,
          curso: valores.curso?.trim() || undefined,
        });
        setValores(vazio);
      }}
    >
      <p className="text-sm text-slate-600">
        Cadastre o integrante no grupo. Só o representante acessa a plataforma; os demais alunos não
        recebem senha. Se a matrícula já existir, informe só ela.
      </p>
      <div className="grid gap-3 sm:grid-cols-2">
        <FormField label="Nome" htmlFor="integrante-nome">
          <Input
            id="integrante-nome"
            required
            value={valores.nome}
            onChange={(event) => setValores((atual) => ({ ...atual, nome: event.target.value }))}
          />
        </FormField>
        <FormField
          label="E-mail"
          htmlFor="integrante-email"
          hint="Opcional. Não cria login na plataforma."
        >
          <Input
            id="integrante-email"
            type="email"
            autoComplete="off"
            value={valores.email}
            onChange={(event) => setValores((atual) => ({ ...atual, email: event.target.value }))}
          />
        </FormField>
        <FormField label="Matrícula" htmlFor="integrante-matricula">
          <Input
            id="integrante-matricula"
            required
            value={valores.matricula}
            onChange={(event) => setValores((atual) => ({ ...atual, matricula: event.target.value }))}
          />
        </FormField>
        <FormField label="Curso" htmlFor="integrante-curso" hint="Opcional. Se vazio, usa o curso da turma.">
          <Input
            id="integrante-curso"
            value={valores.curso}
            onChange={(event) => setValores((atual) => ({ ...atual, curso: event.target.value }))}
          />
        </FormField>
      </div>
      <Button type="submit" loading={loading}>
        Cadastrar e adicionar ao grupo
      </Button>
    </form>
  );
}
