import { FormControl, FormGroup } from '@angular/forms';
import { fieldsMatch, passwordStrength } from './password.validators';

describe('password validators', () => {
  it.each([
    ['', null],
    ['abcdefg1', null],
    ['short1', { passwordStrength: true }],
    ['onlyletters', { passwordStrength: true }],
    ['12345678', { passwordStrength: true }],
  ])('passwordStrength("%s")', (value, expected) => {
    expect(passwordStrength(new FormControl(value))).toEqual(expected);
  });

  it('fieldsMatch flags different values on the group', () => {
    const group = new FormGroup(
      { password: new FormControl('abcdefg1'), confirm: new FormControl('other') },
      { validators: fieldsMatch('password', 'confirm') },
    );

    expect(group.hasError('fieldsMismatch')).toBe(true);

    group.controls.confirm.setValue('abcdefg1');
    expect(group.hasError('fieldsMismatch')).toBe(false);
  });
});
