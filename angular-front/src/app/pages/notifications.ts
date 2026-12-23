import { DatePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { Api, Notification, messageErreur } from '../api';

@Component({
  imports: [DatePipe],
  template: `
    <h1>Notifications</h1>
    @if (erreur()) { <p class="erreur" role="alert">{{ erreur() }}</p> }
    @if (notifications(); as liste) {
      @for (n of liste; track n.id) {
        <article class="carte ligne">
          <p>{{ n.message }}</p>
          <p class="note">{{ n.dateCreation | date: 'dd/MM/yyyy HH:mm' }}</p>
        </article>
      } @empty { <p>Aucune notification. Vous serez prévenu dès qu'une demande sera traitée.</p> }
    }
  `,
})
export class Notifications {
  protected readonly notifications = signal<Notification[] | null>(null);
  protected readonly erreur = signal('');

  constructor() {
    inject(Api).notifications().subscribe({
      next: (n) => this.notifications.set(n),
      error: (e) => this.erreur.set(messageErreur(e)),
    });
  }
}
