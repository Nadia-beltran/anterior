import { describe, it, expect } from 'vitest';
import { parseProblem } from './problem';

describe('parseProblem', () => {
  it('parses problem+json', async () => {
    const res = new Response(JSON.stringify({ status: 400, title: 'Bad', detail: 'X' }), {
      status: 400,
      headers: { 'content-type': 'application/problem+json' },
    });
    const err = await parseProblem(res);
    expect(err?.status).toBe(400);
    expect(err?.title).toBe('Bad');
    expect(err?.detail).toBe('X');
  });
});
