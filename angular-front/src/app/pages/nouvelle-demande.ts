import { DecimalPipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Api, messageErreur } from '../api';

@Component({
  imports: [ReactiveFormsModule, DecimalPipe, RouterLink],
  template: `
    <h1>Demander un crédit</h1>
    @if (reference()) {
      <section class="carte etroit" role="status">
        <h2>Demande enregistrée</h2>
        <p>Votre référence : <strong>{{ reference() }}</strong></p>
        <p>Un conseiller va l'étudier. Vous recevrez une notification.</p>
        <a class="bouton" routerLink="/demandes">Voir mes demandes</a>
      </section>
    } @else if (recapitulatif()) {
      <section class="carte etroit">
        <h2>Vérifiez votre demande</h2>
        <dl>
          <dt>Montant</dt><dd>{{ form.value.montant | number }} MAD</dd>
          <dt>Durée</dt><dd>{{ form.value.dureeMois }} mois</dd>
        </dl>
        <div class="actions">
          <button type="button" [disabled]="envoi()" (click)="confirmer()">Confirmer le dépôt</button>
          <button type="button" class="secondaire" [disabled]="envoi()" (click)="recapitulatif.set(false)">Modifier</button>
        </div>
      </section>
    } @else {
      <form class="carte etroit" [formGroup]="form" (ngSubmit)="verifier()">
        <label for="montant">Montant (MAD)</label>
        <input id="montant" type="number" formControlName="montant" min="1000" max="1000000" step="0.01" />
        @if (form.controls.montant.touched && form.controls.montant.invalid) {
          <p class="erreur">Saisissez un montant entre 1 000 et 1 000 000 MAD.</p>
        }
        <label for="duree">Durée (mois)</label>
        <input id="duree" type="number" formControlName="dureeMois" min="6" max="300" />
        @if (form.controls.dureeMois.touched && form.controls.dureeMois.invalid) {
          <p class="erreur">Saisissez une durée entière entre 6 et 300 mois.</p>
        }
        <div class="actions"><button type="submit">Continuer</button></div>
      </form>
    }
    @if (erreur()) { <p class="erreur" role="alert">{{ erreur() }}</p> }
  `,
})
export class NouvelleDemande {
  private readonly api = inject(Api);
  protected readonly form = inject(FormBuilder).group({
    montant: [null as number | null, [Validators.required, Validators.min(1000), Validators.max(1000000)]],
    dureeMois: [null as number | null,
      [Validators.required, Validators.min(6), Validators.max(300), Validators.pattern(/^\d+$/)]],
  });
  protected readonly recapitulatif = signal(false);
  protected readonly envoi = signal(false);
  protected readonly reference = signal('');
  protected readonly erreur = signal('');

  verifier(): void {
    this.form.markAllAsTouched();
    this.erreur.set('');
    this.recapitulatif.set(this.form.valid);
  }

  confirmer(): void {
    this.envoi.set(true);
    this.erreur.set('');
    this.api.deposer(this.form.value.montant!, this.form.value.dureeMois!).subscribe({
      next: (d) => this.reference.set(d.reference),
      error: (e) => { this.erreur.set(messageErreur(e)); this.envoi.set(false); },
    });
  }
}
