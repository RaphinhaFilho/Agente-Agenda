import type { ReactNode } from 'react';

export interface ColunaTabela<T> {
  chave: string;
  titulo: string;
  render: (item: T) => ReactNode;
  esconderEmMobile?: boolean;
}

interface DataTableProps<T> {
  colunas: ColunaTabela<T>[];
  dados: T[];
  chave: (item: T) => string | number;
  acoes?: (item: T) => ReactNode;
}

export function DataTable<T>({ colunas, dados, chave, acoes }: DataTableProps<T>) {
  return (
    <div className="overflow-x-auto rounded-xl border border-slate-200 bg-white">
      <table className="min-w-full divide-y divide-slate-200 text-left text-sm">
        <thead className="bg-slate-50">
          <tr>
            {colunas.map((coluna) => (
              <th
                key={coluna.chave}
                className={`px-4 py-3 font-semibold text-navy-800 ${coluna.esconderEmMobile ? 'hidden md:table-cell' : ''}`}
              >
                {coluna.titulo}
              </th>
            ))}
            {acoes ? <th className="px-4 py-3 font-semibold text-navy-800">Ações</th> : null}
          </tr>
        </thead>
        <tbody className="divide-y divide-slate-100">
          {dados.map((item) => (
            <tr key={chave(item)} className="hover:bg-slate-50">
              {colunas.map((coluna) => (
                <td
                  key={coluna.chave}
                  className={`px-4 py-3 text-slate-700 ${coluna.esconderEmMobile ? 'hidden md:table-cell' : ''}`}
                >
                  {coluna.render(item)}
                </td>
              ))}
              {acoes ? <td className="px-4 py-3">{acoes(item)}</td> : null}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
