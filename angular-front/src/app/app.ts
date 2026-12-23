import { Component, inject } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { Auth } from './auth';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  templateUrl: './app.html',
})
export class App {
  protected readonly auth = inject(Auth);
  protected readonly liens = this.auth.aRole('CONSEILLER')
    ? [
        { url: '/conseiller/tableau', titre: 'Tableau de bord' },
        { url: '/conseiller/demandes', titre: 'Demandes' },
        { url: '/conseiller/audit', titre: 'Historique' },
      ]
    : this.auth.aRole('CLIENT')
      ? [
          { url: '/comptes', titre: 'Mes comptes' },
          { url: '/credit', titre: 'Demander un crédit' },
          { url: '/demandes', titre: 'Mes demandes' },
          { url: '/notifications', titre: 'Notifications' },
          { url: '/telegram', titre: 'Telegram' },
        ]
      : [];
}
