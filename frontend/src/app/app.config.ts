import { ApplicationConfig } from '@angular/core';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { provideRouter } from '@angular/router';
import { authHttpInterceptorFn, provideAuth0 } from '@auth0/auth0-angular';

import { routes } from './app.routes';
import { environment } from '../environments/environment';

export const appConfig: ApplicationConfig = {
  providers: [
    provideRouter(routes),

    provideHttpClient(withInterceptors([authHttpInterceptorFn])),

    provideAuth0({
      domain: environment.AUTH0_DOMAIN,
      clientId: environment.AUTH0_CLIENT_ID,

      authorizationParams: {
        redirect_uri: window.location.origin,
        audience: environment.AUTH0_AUDIENCE,
        scope: environment.AUTH0_SCOPE,
      },

      httpInterceptor: {
        allowedList: [`${environment.API_URL}/*`],
      },
    }),
  ],
};
