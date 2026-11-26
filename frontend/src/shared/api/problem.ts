export interface ProblemDetail {
  status: number;
  title: string;
  detail: string;
  type?: string;
  instance?: string;
}

export class ProblemDetailError extends Error implements ProblemDetail {
  status: number;
  title: string;
  detail: string;
  type?: string;
  instance?: string;

  constructor(p: ProblemDetail) {
    super(p.detail || p.title);
    this.name = 'ProblemDetailError';
    this.status = p.status;
    this.title = p.title;
    this.detail = p.detail;
    this.type = p.type;
    this.instance = p.instance;
  }
}

export async function parseProblem(res: Response): Promise<ProblemDetailError | null> {
  const ct = res.headers.get('content-type') ?? '';
  if (!ct.includes('application/problem+json')) return null;
  try {
    const json = (await res.json()) as Partial<ProblemDetail>;
    return new ProblemDetailError({
      status: json.status ?? res.status,
      title: json.title ?? res.statusText,
      detail: json.detail ?? '',
      type: json.type,
      instance: json.instance,
    });
  } catch {
    return new ProblemDetailError({
      status: res.status,
      title: res.statusText,
      detail: '',
    });
  }
}
