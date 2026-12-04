import { en } from "./messages.en";
import { id, type Messages } from "./messages.id";
import { marketingId } from "./messages.marketing.id";
import { marketingEn } from "./messages.marketing.en";

export type { Messages };
/** Keys of browser copy. Marketing copy is composed separately for server-rendered pages. */
export type TextKey = { [K in keyof Messages]: Messages[K] extends string ? K : never }[keyof Messages];
export const MESSAGES = {
  "id-ID": { ...id, mkt: marketingId },
  "en-US": { ...en, mkt: marketingEn }
};
