export interface AccessResponse {
  accessToken: string;
  expiresIn: number;
}

export class Session {
  private accessToken: string | null = null;
  private expiresAt: number | null = null;

  set(access: AccessResponse): void {
    this.accessToken = access.accessToken;
    this.expiresAt = Date.now() + access.expiresIn * 1000;
  }

  getAccessToken(): string | null {
    return this.accessToken;
  }

  getExpiresAt(): number | null {
    return this.expiresAt;
  }

  isExpiringSoon(marginMs = 60_000): boolean {
    if (this.expiresAt === null) return true;
    return Date.now() + marginMs >= this.expiresAt;
  }

  clear(): void {
    this.accessToken = null;
    this.expiresAt = null;
  }

  hasSession(): boolean {
    return this.accessToken !== null;
  }
}

export const session = new Session();
