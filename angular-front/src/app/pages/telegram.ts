import { DatePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { Api, messageErreur } from '../api';

@Component({
  imports: [DatePipe],
  template: `
    <h1>Lier Telegram</h1>
    <section class="carte etroit">
      @if (lie()) { <p>Un compte Telegram est déjà lié. Un nouveau code permet de le remplacer.</p> }
      @else { <p>Liez votre compte pour déposer et suivre vos demandes depuis le chatbot.</p> }
      @if (code(); as c) {
        <p>Envoyez ce message au bot E-Bank :</p>
        <p class="code">/lier {{ c.code }}</p>
        <p class="note">Valable une seule fois, jusqu'à {{ c.expiration | date: 'HH:mm' }}. Ne le partagez pas.</p>
      }
      <button type="button" (click)="generer()">{{ code() ? 'Générer un autre code' : 'Générer un code' }}</button>
    </section>
    @if (erreur()) { <p class="erreur" role="alert">{{ erreur() }}</p> }
  `,
})
export class Telegram {
  private readonly api = inject(Api);
  protected readonly lie = signal(false);
  protected readonly code = signal<{ code: string; expiration: string } | null>(null);
  protected readonly erreur = signal('');

  constructor() {
    this.api.lienTelegram().subscribe({
      next: (l) => this.lie.set(l.lie),
      error: (e) => this.erreur.set(messageErreur(e)),
    });
  }

  generer(): void {
    this.erreur.set('');
    this.api.codeTelegram().subscribe({
      next: (c) => this.code.set(c),
      error: (e) => this.erreur.set(messageErreur(e)),
    });
  }
}
