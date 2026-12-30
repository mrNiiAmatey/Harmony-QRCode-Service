const $ = (id) => document.getElementById(id);
const form = $('form');
const qr = $('qr');
const message = $('message');
const download = $('download');
const copy = $('copy');

const HINTS = {
  L: 'Still scans with about 7% of the code covered. Gives the simplest pattern.',
  M: 'Still scans with about 15% of the code covered. Good for most uses.',
  Q: 'Still scans with about 25% of the code covered. Good for print and packaging.',
  H: 'Still scans with about 30% of the code covered. Gives the densest pattern.',
};
const EMPTY = {
  link: 'Enter a web address to see your code',
  text: 'Type some text to see your code',
  email: 'Enter an email address to see your code',
  phone: 'Enter a phone number to see your code',
};

const choice = (name) => form.elements[name].value;

/** Turns the visible fields into the string stored in the QR code. */
function contents() {
  const value = (id) => $(id).value.trim();
  switch (choice('kind')) {
    case 'link': {
      const url = value('link');
      return !url || /^[a-z][a-z\d+.-]*:/i.test(url) && !/^[^/]+:\d/.test(url) ? url : `https://${url}`;
    }
    case 'email': {
      const subject = value('subject');
      return value('email') && `mailto:${value('email')}${subject && `?subject=${encodeURIComponent(subject)}`}`;
    }
    case 'phone': {
      const number = value('phone').replace(/[^\d+*#]/g, '');
      return number && `tel:${number}`;
    }
    default:
      return value('text');
  }
}

let timer;
let request;
let imageUrl;
let apiUrl;

function showMessage(text) {
  qr.hidden = true;
  message.hidden = false;
  message.textContent = text;
}

function setReady(ready) {
  copy.disabled = !ready;
  download.setAttribute('aria-disabled', String(!ready));
  if (!ready) download.removeAttribute('href');
}

async function generate() {
  const text = contents();
  if (!text) return showMessage(EMPTY[choice('kind')]);

  const type = choice('type');
  const query = new URLSearchParams({
    contents: text, size: $('size').value, correction: choice('correction'), type,
  });
  const url = new URL(`api/qrcode?${query}`, document.baseURI).href;
  const { signal } = request = new AbortController();

  try {
    const response = await fetch(url, { signal });
    if (!response.ok) {
      const body = await response.json().catch(() => ({}));
      // The API answers 500 when the text does not fit in a QR code.
      return showMessage(response.status === 500
        ? 'This is too long for a QR code. Shorten it or lower the damage tolerance.'
        : body.error || 'The code could not be made. Try again.');
    }
    const blob = await response.blob();
    if (signal.aborted) return;

    URL.revokeObjectURL(imageUrl);
    imageUrl = URL.createObjectURL(blob);
    apiUrl = url;
    qr.src = imageUrl;
    qr.alt = `QR code for ${text.slice(0, 120)}`;
    qr.hidden = false;
    message.hidden = true;
    download.href = imageUrl;
    download.download = `harmony-qr.${type === 'jpeg' ? 'jpg' : type}`;
    setReady(true);
  } catch (error) {
    if (error.name !== 'AbortError') showMessage('Can’t reach the QR service. Check that it is running.');
  }
}

function update() {
  const kind = choice('kind');
  document.body.dataset.kind = kind;
  for (const field of form.querySelectorAll('[data-for]')) field.hidden = field.dataset.for !== kind;
  $('size-out').textContent = `${$('size').value} px`;
  $('hint').textContent = HINTS[choice('correction')];
  download.textContent = `Download ${choice('type').toUpperCase()}`;

  // Old results must not be downloadable once the inputs have changed.
  setReady(false);
  request?.abort();
  clearTimeout(timer);
  timer = setTimeout(generate, 200);
}

form.addEventListener('input', update);
form.addEventListener('submit', (event) => event.preventDefault());

/** The clipboard API is missing on plain HTTP hosts, so fall back to a selection copy. */
async function copyText(text) {
  try {
    await navigator.clipboard.writeText(text);
    return true;
  } catch {
    const field = document.createElement('textarea');
    field.value = text;
    field.style.cssText = 'position:fixed;opacity:0';
    document.body.append(field);
    field.select();
    const copied = document.execCommand('copy');
    field.remove();
    copy.focus();
    return copied;
  }
}

copy.addEventListener('click', async () => {
  copy.textContent = await copyText(apiUrl) ? 'Copied' : 'Copy failed';
  setTimeout(() => { copy.textContent = 'Copy API link'; }, 1600);
});

update();
